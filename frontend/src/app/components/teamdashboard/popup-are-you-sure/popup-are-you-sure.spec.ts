import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PopupAreYouSure } from './popup-are-you-sure';

describe('PopupAreYouSure', () => {
  let component: PopupAreYouSure;
  let fixture: ComponentFixture<PopupAreYouSure>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PopupAreYouSure],
    }).compileComponents();

    fixture = TestBed.createComponent(PopupAreYouSure);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
