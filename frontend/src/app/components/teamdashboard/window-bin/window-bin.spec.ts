import { ComponentFixture, TestBed } from '@angular/core/testing';

import { WindowBin } from './window-bin';

describe('WindowBin', () => {
  let component: WindowBin;
  let fixture: ComponentFixture<WindowBin>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [WindowBin],
    }).compileComponents();

    fixture = TestBed.createComponent(WindowBin);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
