import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DodatniPodaciOKartiComponent } from './dodatni-podaci-o-karti.component';

describe('DodatniPodaciOKartiComponent', () => {
  let component: DodatniPodaciOKartiComponent;
  let fixture: ComponentFixture<DodatniPodaciOKartiComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ DodatniPodaciOKartiComponent ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(DodatniPodaciOKartiComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
