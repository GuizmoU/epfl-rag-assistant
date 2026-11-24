import {Component, signal} from '@angular/core';
import {Message} from '../models/Chat';
import {FormsModule} from '@angular/forms';

@Component({
  imports: [FormsModule],
  selector: 'app-chat',
  styleUrl: './chat.css',
  templateUrl: './chat.html',
})
export class Chat {
    protected readonly messages = signal<Message[]>([]);
    protected readonly question = signal('');

    protected send(): void {
      const text = this.question().trim();
      if (!text) return;

      // add question to the messages
      this.messages.update(list => [...list, {
        role: 'user',
        text,
      }]);
      this.question.set('')

      // temp fake answer
      this.messages.update(list => [...list, {
        role: 'assistant',
        text: 'temporary fake answer',
        sources: [{
          document: "fake-document.pdf",
          page: 2
        }]
      }]);
    }
}
