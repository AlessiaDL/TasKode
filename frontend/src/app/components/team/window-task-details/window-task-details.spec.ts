import { ComponentFixture, TestBed } from '@angular/core/testing';

import { WindowTaskDetails } from './window-task-details';

describe('WindowTaskDetails', () => {
  let component: WindowTaskDetails;
  let fixture: ComponentFixture<WindowTaskDetails>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [WindowTaskDetails],
    }).compileComponents();

    fixture = TestBed.createComponent(WindowTaskDetails);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
