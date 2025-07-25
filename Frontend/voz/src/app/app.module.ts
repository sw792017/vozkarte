import { BrowserModule } from '@angular/platform-browser';
import { NgModule } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpClientModule } from '@angular/common/http';

import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';
import { HomeComponent } from './component/home/home.component';
import { MenuComponent } from './component/menu/menu.component';
import { LoginComponent } from './component/login/login.component';
import { RegisterComponent } from './component/register/register.component';
import { ReactiveFormsModule } from '@angular/forms';
import { AdminDashComponent } from './component/admin-dash/admin-dash.component';
import { ProfileComponent } from './component/profile/profile.component';
import { AddAdminComponent } from './component/add-admin/add-admin.component';
import { UserListComponent } from './component/user-list/user-list.component';
import { UserProfileComponent } from './component/user-profile/user-profile.component';
import { PaymentComponent } from './component/payment/payment.component';
import { SuccessComponent } from './component/success/success.component';
import { CancelComponent } from './component/cancel/cancel.component';
import { DodajVozComponent } from './component/dodaj-voz/dodaj-voz.component';
import { DodajStanicuComponent } from './component/dodaj-stanicu/dodaj-stanicu.component';
import { NapraviRutuComponent } from './component/napravi-rutu/napravi-rutu.component';
import { RouteListComponent } from './component/route-list/route-list.component';
import { PogledajRutuComponent } from './component/pogledaj-rutu/pogledaj-rutu.component';
import { DodatniPodaciOKartiComponent } from './component/dodatni-podaci-o-karti/dodatni-podaci-o-karti.component';
import { KarteListComponent } from './component/karte-list/karte-list.component';
import { PogledajKartuComponent } from './component/pogledaj-kartu/pogledaj-kartu.component';
import { KarteMojeListComponent } from './component/karte-moje-list/karte-moje-list.component';
import { AddConductorComponent } from './component/add-conductor/add-conductor.component';
import { SkenirajKartuComponent } from './component/skeniraj-kartu/skeniraj-kartu.component';
import { PregledVozovaComponent } from './component/pregled-vozova/pregled-vozova.component';
import { PregledStanicaComponent } from './component/pregled-stanica/pregled-stanica.component';

@NgModule({
  declarations: [
    AppComponent,
    HomeComponent,
    MenuComponent,
    LoginComponent,
    RegisterComponent,
    AdminDashComponent,
    ProfileComponent,
    AddAdminComponent,
    UserListComponent,
    UserProfileComponent,
    PaymentComponent,
    SuccessComponent,
    CancelComponent,
    DodajVozComponent,
    DodajStanicuComponent,
    NapraviRutuComponent,
    RouteListComponent,
    PogledajRutuComponent,
    DodatniPodaciOKartiComponent,
    KarteListComponent,
    PogledajKartuComponent,
    KarteMojeListComponent,
    AddConductorComponent,
    SkenirajKartuComponent,
    PregledVozovaComponent,
    PregledStanicaComponent
  ],
  imports: [
    BrowserModule,
    FormsModule,
    HttpClientModule,
    AppRoutingModule,
    ReactiveFormsModule  
  ],
  providers: [],
  bootstrap: [AppComponent]
})
export class AppModule { }
