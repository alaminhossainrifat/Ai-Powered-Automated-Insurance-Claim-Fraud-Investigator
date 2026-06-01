import { ComponentFixture, TestBed } from '@angular/core/testing';

import { FraudReport } from './fraud-report';

describe('FraudReport', () => {
  let component: FraudReport;
  let fixture: ComponentFixture<FraudReport>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [FraudReport]
    })
    .compileComponents();

    fixture = TestBed.createComponent(FraudReport);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
