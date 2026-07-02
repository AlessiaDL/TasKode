import { ComponentFixture, TestBed } from '@angular/core/testing';

import { WindowRepo } from './window-repo';

describe('WindowRepo', () => {
  let component: WindowRepo;
  let fixture: ComponentFixture<WindowRepo>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [WindowRepo],
    }).compileComponents();

    fixture = TestBed.createComponent(WindowRepo);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
