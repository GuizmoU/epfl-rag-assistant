import {Component, signal} from '@angular/core';
import {Message} from '../models/chat';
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
    protected readonly thinking = signal(false);

    protected send(): void {
      const text = this.question().trim();
      if (!text) return;

      this.thinking.set(true)

      // add question to the messages
      this.messages.update(list => [...list, {
        role: 'user',
        text,
      }]);
      this.question.set('')

      this.thinking.set(false);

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

    protected clearConversation(): void {
      this.messages.set([])
    }
}
