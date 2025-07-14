export interface GetScheduleWithTimeDto {
  id: number;
  stationName: string;
  sequenceNumber: number;
  arrivalTimeAtStation: string; // ISO string iz backend-a
}

export interface GetRouteWithTimeDto {
  id: number;
  name: string;
  trainName: string;
  departureTime: string; // ISO string
  schedulesWithTimes: GetScheduleWithTimeDto[];
}