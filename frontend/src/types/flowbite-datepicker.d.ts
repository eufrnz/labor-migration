declare module "flowbite-datepicker" {
  export type DatepickerOptions = {
    language?: string;
    autohide?: boolean;
    format?: string;
    maxDate?: Date;
    minDate?: Date;
    clearBtn?: boolean;
    todayBtn?: boolean;
    todayBtnMode?: 0 | 1;
  };

  export class Datepicker {
    static locales: Record<string, unknown>;
    constructor(element: HTMLElement, options?: DatepickerOptions);
    destroy(): void;
  }
}
