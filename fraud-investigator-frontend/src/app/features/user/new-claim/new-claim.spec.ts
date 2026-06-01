import { ComponentFixture, TestBed } from '@angular/core/testing';

import { NewClaim } from './new-claim';

describe('NewClaim', () => {
  let component: NewClaim;
  let fixture: ComponentFixture<NewClaim>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [NewClaim]
    })
    .compileComponents();

    fixture = TestBed.createComponent(NewClaim);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
