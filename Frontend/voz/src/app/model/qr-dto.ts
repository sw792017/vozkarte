export interface QrDto {
    ticketId: number;
    departureTime: number;

    startStation: string;
    endStation: string;

    returnTicket: boolean;
    numberOfPassengers: number;
    stripePaymentIntentId: string;
    status: string;
    train: string;
}