import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PregledVozovaComponent } from './pregled-vozova.component';

describe('PregledVozovaComponent', () => {
  let component: PregledVozovaComponent;
  let fixture: ComponentFixture<PregledVozovaComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ PregledVozovaComponent ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(PregledVozovaComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
