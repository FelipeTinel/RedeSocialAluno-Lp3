import { inject, Service, signal } from '@angular/core';
import { NotificationDTO } from '../dtos/notification.dto';
import { Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { RxStomp } from '@stomp/rx-stomp';

@Service()
export class NotificationService {

    private readonly rxStomp = new RxStomp();
    private readonly destination = "/ws/notifications"

}
