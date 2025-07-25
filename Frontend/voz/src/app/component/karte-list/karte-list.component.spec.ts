import { ComponentFixture, TestBed } from '@angular/core/testing';

import { KarteListComponent } from './karte-list.component';

describe('KarteListComponent', () => {
  let component: KarteListComponent;
  let fixture: ComponentFixture<KarteListComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ KarteListComponent ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(KarteListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
