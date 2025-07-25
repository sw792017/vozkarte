import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PogledajKartuComponent } from './pogledaj-kartu.component';

describe('PogledajKartuComponent', () => {
  let component: PogledajKartuComponent;
  let fixture: ComponentFixture<PogledajKartuComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ PogledajKartuComponent ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(PogledajKartuComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
