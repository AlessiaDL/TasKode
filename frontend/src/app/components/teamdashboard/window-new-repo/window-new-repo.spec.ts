import { ComponentFixture, TestBed } from '@angular/core/testing';

import { WindowNewRepo } from './window-new-repo';

describe('WindowNewRepo', () => {
  let component: WindowNewRepo;
  let fixture: ComponentFixture<WindowNewRepo>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [WindowNewRepo],
    }).compileComponents();

    fixture = TestBed.createComponent(WindowNewRepo);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
