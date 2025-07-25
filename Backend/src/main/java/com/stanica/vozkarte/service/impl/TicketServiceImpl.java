package com.stanica.vozkarte.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.zxing.*;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.qrcode.QRCodeReader;
import com.google.zxing.qrcode.QRCodeWriter;
import com.stanica.vozkarte.dto.*;
import com.stanica.vozkarte.entity.*;
import com.stanica.vozkarte.mapper.TicketMapper;
import com.stanica.vozkarte.repository.*;
import com.stanica.vozkarte.security.CryptoUtil;
import com.stanica.vozkarte.service.TicketService;
import com.stanica.vozkarte.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.Hashtable;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class TicketServiceImpl implements TicketService {
    private RouteRepository routeRepository;
    private TicketRepository ticketRepository;
    private TicketClassRepository ticketClassRepository;
    private LineRepository lineRepository;
    private ScheduleRepository scheduleRepository;
    private TicketMapper ticketMapper;
    private UserService userService;
    private MailService mailService;

    @Override
    public Ticket napraviSaOsnovnimPodacia(TicketBasicInfoDTO ticketBasicInfoDTO, KartaPretragaDTO karta, User user) {
        Ticket ticket = new Ticket();
        ticket.setUser(user);
        ticket.setPurchaseTime(LocalDateTime.now());//za slucaj da odustane od kupovine, nepotpune karte se brisu ako su starije od 1h

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy - HH:mm");
        ticket.setDepartureTime(LocalDateTime.parse(karta.getDatum_polaska(), formatter));
        ticket.setArrivalTime(LocalDateTime.parse(karta.getDatum_dolaska(), formatter));
        ticket.setStartStation(karta.getPocetna_stanice());
        ticket.setEndStation(karta.getKrajna_stanice());
        ticket.setNumberOfPassengers(ticketBasicInfoDTO.getNumberOfPassengers());
        ticket.setReturnTicket(!ticketBasicInfoDTO.isOneWay());
        ticket.setStatus(TicketStatus.PROCESSING);

        Optional<Line> foundLine = lineRepository.findById(ticketBasicInfoDTO.getLineId());
        ticket.setLine(foundLine.orElseThrow(() -> new RuntimeException("Linija nije pronađena")));

        if(ticketBasicInfoDTO.getTicketClass() == 1)//cena za prvu klasu
            ticket.setPrice(karta.getCena1()*ticketBasicInfoDTO.getNumberOfPassengers());
        else{//cena za drugu klasu
            ticket.setPrice(karta.getCena2()*ticketBasicInfoDTO.getNumberOfPassengers());
        }

        Optional<TicketClass> ticketClass = ticketClassRepository.findById(ticketBasicInfoDTO.getTicketClass());
        ticket.setTicketClass(ticketClass.orElseThrow(() -> new RuntimeException("Klasa tiketa nije pronađena")));

        return ticket;
    }

    @Override
    public Ticket dodajInfomracijeKorisnika(DodatniPodaciDTO dodatniPodaciDTO) {

        Ticket ticket = ticketRepository.findById(dodatniPodaciDTO.getTicketId()).orElseThrow(() -> new RuntimeException("Karta nije pronađena"));

        ticket.setEmail(dodatniPodaciDTO.getEmail());
        ticket.setFirstName(dodatniPodaciDTO.getFirstName());
        ticket.setLastName(dodatniPodaciDTO.getLastName());
        ticket.setPhone(dodatniPodaciDTO.getPhone());
        ticket.setBirthDate(dodatniPodaciDTO.getBirthDate().toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate());

        ticketRepository.save(ticket);

        return ticket;
    }

    @Override
    public Long saveTicket(Ticket ticket) {
        return ticketRepository.save(ticket).getId();
    }

    @Override
    public void oznaciKartuKaoKupljenu(Long ticketId, String sessionId, int quantity, Long ticketClassId) throws Exception {
        Ticket ticket = ticketRepository.findById((Long) ticketId).orElseThrow(() -> new RuntimeException("Karta nije pronađena"));

        ticket.setStatus(TicketStatus.ACTIVE);
        ticket.setStripePaymentIntentId(sessionId);

        QrDTO qrDTO = new QrDTO(
                ticketId,
                toUnixTimestamp(ticket.getDepartureTime()),
                ticket.getStartStation(),
                ticket.getEndStation(),
                ticket.isReturnTicket(),
                ticket.getNumberOfPassengers(),
                ticket.getStripePaymentIntentId(),
                ticket.getStatus().name(),
                ticket.getLine().getRoute().getTrain().getName()
        );
        byte[] qr = generisiQr(qrDTO);
        ticket.setQrCode(qr);

        TicketClass ticketClass = ticketClassRepository.findById(ticketClassId).orElseThrow(() -> new RuntimeException("Klasa nije pronađena"));
        updateBrSlobodnihMesta(ticket, quantity, ticketClass);
        ticketRepository.save(ticket);

        mailService.sendMailAttachments(ticket.getEmail(), "Kupljena karta!", "Hvala vam na kupovini.\nIspod mozete da vidite QR kod", qr);
    }

    public static long toUnixTimestamp(LocalDateTime localDateTime) {
        // Pretvori LocalDateTime u Unix timestamp sa UTC vremenskom zonom
        return localDateTime.toEpochSecond(ZoneOffset.UTC);
    }

    public static LocalDateTime fromUnixTimestamp(long timestamp) {
        // Pretvori Unix timestamp u LocalDateTime
        return LocalDateTime.ofEpochSecond(timestamp, 0, ZoneOffset.UTC);
    }

    public byte[] generisiQr(QrDTO qrDTO) throws Exception {
        // Prvo kreiramo JSON string iz QrDTO objekta
        ObjectMapper objectMapper = new ObjectMapper();
        String jsonString = objectMapper.writeValueAsString(qrDTO);

        // Enkriptujemo JSON string
        String encryptedData = CryptoUtil.encrypt(jsonString);

        // Generišemo QR kod sa enkriptovanim stringom
        return generateQRCode(encryptedData);
    }

    private byte[] generateQRCode(String data) throws WriterException, IOException {
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        Hashtable<EncodeHintType, Object> hints = new Hashtable<>();
        hints.put(EncodeHintType.MARGIN, 1); // Povećanje margine

        // Kreiramo QR kod
        com.google.zxing.common.BitMatrix bitMatrix = qrCodeWriter.encode(data, BarcodeFormat.QR_CODE, 300, 300, hints);

        // Konvertujemo QR kod u byte[] format
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(bitMatrix, "PNG", outputStream);
        return outputStream.toByteArray();
    }

    @Override
    public QrDTO procitajQr(String encryptedData) throws Exception {
        // Dekriptujemo podatke (ovde je enkriptovani string)
        String decryptedJson = CryptoUtil.decrypt(encryptedData);

        // Pretvaramo dekriptovani JSON string u QrDTO objekat
        ObjectMapper objectMapper = new ObjectMapper();
        QrDTO qrDTO = objectMapper.readValue(decryptedJson, QrDTO.class);
        if (ponistiKartu(qrDTO.getTicketId()))
            return qrDTO;
        return null;
    }

    private boolean ponistiKartu(Long ticketId) {
        Ticket ticket = ticketRepository.findById((Long) ticketId).orElseThrow(() -> new RuntimeException("Karta nije pronađena"));
        if (ticket.getStatus() != TicketStatus.ACTIVE) {
            return false;//Karta je vez iskoriscena
        }
        ticket.setStatus(TicketStatus.USED);
        ticketRepository.save(ticket);
        mailService.sendMail(ticket.getEmail(), "Ocitana Karta", "Vasa karta je ocitana i ponistena.");
        return true;
    }

    private String decodeQRCode(BufferedImage bufferedImage) throws NotFoundException, ChecksumException, FormatException {
        // Inicijalizacija ZXing QRCodeReader
        QRCodeReader reader = new QRCodeReader();
        LuminanceSource source = new BufferedImageLuminanceSource(bufferedImage);
        BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));

        // Dekodiranje QR koda
        Result result = reader.decode(bitmap);
        return result.getText();
    }

    private void updateBrSlobodnihMesta(Ticket ticket, int quantity, TicketClass ticketClass) {
        Long routeId = ticket.getLine().getRoute().getId();
        Route route = routeRepository.findById(routeId).orElseThrow(() -> new RuntimeException("Ruta nije pronađena"));;

        Long startId = ticket.getLine().getStartStation().getId();
        Long endId = ticket.getLine().getEndStation().getId();

        // Pronađi seqNumber za start i end
        int startSeq = -1;
        int endSeq = -1;

        List<Schedule> rasporedi = scheduleRepository.findByRoute(route);
        for (Schedule s : rasporedi) {
            if (s.getStation().getId().equals(startId)) {
                startSeq = s.getSequenceNumber();
            } else if (s.getStation().getId().equals(endId)) {
                endSeq = s.getSequenceNumber();
            }
        }

        // Ako nije pronađeno, baci grešku
        if (startSeq == -1 || endSeq == -1) {
            throw new RuntimeException("Start ili end stanica nije pronađena u rasporedu.");
        }


        int finalStartSeq = startSeq;
        int finalEndSeq = endSeq;
        List<Schedule> staniceIzmedju = rasporedi.stream()
                .filter(s -> s.getSequenceNumber() >= finalStartSeq && s.getSequenceNumber() < finalEndSeq)
                .sorted(Comparator.comparingInt(Schedule::getSequenceNumber)) // ako želiš redosled
                .collect(Collectors.toList());

        for (Schedule s : staniceIzmedju) {
            System.out.println(s.getId() + ") " + s.getStation().getName() + " Putnima " + quantity + " Klasa " + ticketClass.getClass().getName() );

            if(ticketClass.getId() == 1)
                s.setAvailableSeatsClass1(s.getAvailableSeatsClass1() - quantity);
            else
                s.setAvailableSeatsClass2(s.getAvailableSeatsClass2() - quantity);

            scheduleRepository.save(s);
        }

        return;
    }


    @Override
    public Page<QrDTO> getAllQrDto(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ticketRepository.findAll(pageable)
                .map(ticketMapper::mapToQrDTO);
    }

    @Override
    public Page<QrDTO> getMyQrDto(int page, int size, HttpServletRequest request) {
        Pageable pageable = PageRequest.of(page, size);
        User currentUser = userService.getMe(request);
        return ticketRepository.findAllByUser(currentUser, pageable)
                .map(ticketMapper::mapToQrDTO);
    }

    public TicketDTO getTicketById(Long id) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Karta nije pronađena"));
        return ticketMapper.mapToTicketDTO(ticket);
    }
}
