import { ComponentFixture, TestBed } from '@angular/core/testing';

import { SkenirajKartuComponent } from './skeniraj-kartu.component';

describe('SkenirajKartuComponent', () => {
  let component: SkenirajKartuComponent;
  let fixture: ComponentFixture<SkenirajKartuComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ SkenirajKartuComponent ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(SkenirajKartuComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
