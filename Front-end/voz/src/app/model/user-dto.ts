export interface UserDTO{
    id:number
    email:string;
    role:string;

    firstName:string;
    lastName:string;
    dateOfBirth:Date;
    phone:string;

    verified:boolean;
}