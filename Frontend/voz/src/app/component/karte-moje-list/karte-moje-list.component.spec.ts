import { ComponentFixture, TestBed } from '@angular/core/testing';

import { KarteMojeListComponent } from './karte-moje-list.component';

describe('KarteMojeListComponent', () => {
  let component: KarteMojeListComponent;
  let fixture: ComponentFixture<KarteMojeListComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ KarteMojeListComponent ]
    })
    .compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(KarteMojeListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
