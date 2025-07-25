import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PregledStanicaComponent } from './pregled-stanica.component';

describe('PregledStanicaComponent', () => {
  let component: PregledStanicaComponent;
  let fixture: ComponentFixture<PregledStanicaComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ PregledStanicaComponent ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(PregledStanicaComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
