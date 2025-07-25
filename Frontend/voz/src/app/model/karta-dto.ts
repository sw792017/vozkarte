export interface kartaDto {
  id: number;

  distance: number;
  userImeIPrezime: string;
  ticketClass: string;

  departureTime: string;  // ISO string, backend šalje LocalDateTime → automatski pretvara u ISO
  arrivalTime: string;

  startStation: string;
  endStation: string;
  price: number;
  numberOfPassengers: number;

  firstName: string;
  lastName: string;
  dateOfBirth: string;  // LocalDate → string u formatu 'YYYY-MM-DD'
  email: string;
  phone: string;

  purchaseTime: string;
  returnTicket: boolean;
  status: string;
  stripePaymentIntentId: string;

  qrCode: string;  // Base64 enkodovan string
}