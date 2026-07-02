import { ComponentFixture, TestBed } from '@angular/core/testing';

import { WindowTeamHistory } from './window-history';

describe('WindowTeamHistory', () => {
  let component: WindowTeamHistory;
  let fixture: ComponentFixture<WindowTeamHistory>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [WindowTeamHistory],
    }).compileComponents();

    fixture = TestBed.createComponent(WindowTeamHistory);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
