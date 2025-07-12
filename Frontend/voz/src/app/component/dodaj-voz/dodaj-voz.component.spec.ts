import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DodajVozComponent } from './dodaj-voz.component';

describe('DodajVozComponent', () => {
  let component: DodajVozComponent;
  let fixture: ComponentFixture<DodajVozComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ DodajVozComponent ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(DodajVozComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
