export interface GetScheduleDto {
  id: number;
  stationName: string;
  sequenceNumber: number;
  availableSeatsClass1: number;
  availableSeatsClass2: number;
  distance: number;
  travelTimeToNextStation: number;
}

export interface GetLineDto {
  id: number;
  startStationName: string;
  endStationName: string;
  departureTime: string;
  arrivalTime: string;
}

export interface GetRouteDto {
  id: number;
  name: string;
  trainName: string;
  departureTime: string;
  schedules: GetScheduleDto[];
  lines: GetLineDto[];
}