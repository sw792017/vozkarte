import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PogledajRutuComponent } from './pogledaj-rutu.component';

describe('PogledajRutuComponent', () => {
  let component: PogledajRutuComponent;
  let fixture: ComponentFixture<PogledajRutuComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ PogledajRutuComponent ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(PogledajRutuComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
