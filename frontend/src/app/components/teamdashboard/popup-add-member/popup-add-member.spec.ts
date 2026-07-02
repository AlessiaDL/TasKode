import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PopupAddMember } from './popup-add-member';

describe('PopupAddMember', () => {
  let component: PopupAddMember;
  let fixture: ComponentFixture<PopupAddMember>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PopupAddMember],
    }).compileComponents();

    fixture = TestBed.createComponent(PopupAddMember);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
