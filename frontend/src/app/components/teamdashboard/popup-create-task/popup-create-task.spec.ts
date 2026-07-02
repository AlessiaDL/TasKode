import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PopupCreateTask } from './popup-create-task';

describe('PopupCreateTask', () => {
  let component: PopupCreateTask;
  let fixture: ComponentFixture<PopupCreateTask>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PopupCreateTask],
    }).compileComponents();

    fixture = TestBed.createComponent(PopupCreateTask);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
