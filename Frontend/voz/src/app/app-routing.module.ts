import { NgModule } from '@angular/core';
import { Routes, RouterModule } from '@angular/router';
import { HomeComponent } from './component/home/home.component';
import { LoginComponent } from './component/login/login.component';
import { RegisterComponent } from './component/register/register.component';
import { AdminDashComponent } from './component/admin-dash/admin-dash.component';
import { ProfileComponent } from './component/profile/profile.component';
import { AddAdminComponent } from './component/add-admin/add-admin.component';
import { UserListComponent } from './component/user-list/user-list.component';
import { UserProfileComponent } from './component/user-profile/user-profile.component';
import { CancelComponent } from './component/cancel/cancel.component';
import { SuccessComponent } from './component/success/success.component';
import { DodajVozComponent } from './component/dodaj-voz/dodaj-voz.component';
import { DodajStanicuComponent } from './component/dodaj-stanicu/dodaj-stanicu.component';
import { NapraviRutuComponent } from './component/napravi-rutu/napravi-rutu.component';
import { RouteListComponent } from './component/route-list/route-list.component';
import { PogledajRutuComponent } from './component/pogledaj-rutu/pogledaj-rutu.component';
import { DodatniPodaciOKartiComponent } from './component/dodatni-podaci-o-karti/dodatni-podaci-o-karti.component';

const routes: Routes = [
  { path: '', component: HomeComponent },
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  { path: 'admin-dash', component:AdminDashComponent },
  { path: 'profile', component:ProfileComponent },
  { path: 'user-list', component:UserListComponent },
  { path: 'dodaj-admin', component:AddAdminComponent },
  { path: 'user-profile/:id', component: UserProfileComponent },
  { path: 'success', component: SuccessComponent },
  { path: 'cancel', component: CancelComponent },
  { path: 'dodaj-voz', component: DodajVozComponent },
  { path: 'dodaj-stanicu', component: DodajStanicuComponent },
  { path: 'napravi-rutu', component: NapraviRutuComponent },
  { path: 'pogledaj-rute', component: RouteListComponent },
  { path: 'ruta/:id', component: PogledajRutuComponent },
  { path: 'dodatniPodaci/:id', component: DodatniPodaciOKartiComponent },
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
