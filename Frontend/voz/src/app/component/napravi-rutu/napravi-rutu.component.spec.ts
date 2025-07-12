import { ComponentFixture, TestBed } from '@angular/core/testing';

import { NapraviRutuComponent } from './napravi-rutu.component';

describe('NapraviRutuComponent', () => {
  let component: NapraviRutuComponent;
  let fixture: ComponentFixture<NapraviRutuComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ NapraviRutuComponent ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(NapraviRutuComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
