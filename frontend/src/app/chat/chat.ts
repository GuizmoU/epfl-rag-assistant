import {Component, inject, signal} from '@angular/core';
import {Message} from '../models/chat';
import {FormsModule} from '@angular/forms';
import {ChatApi} from '../services/chat-api';

@Component({
  imports: [FormsModule],
  selector: 'app-chat',
  styleUrl: './chat.css',
  templateUrl: './chat.html',
})
export class Chat {
    private readonly chatApi = inject(ChatApi);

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

      this.chatApi.ask(text).subscribe({
        next: response => {
          this.messages.update(list => [...list, {
            role: 'assistant',
            text: response.answer,
            sources: response.sources
          }]);
          this.thinking.set(false);
        },
        error: () => {
          this.messages.update(list => [...list, {
            role: 'assistant',
            text: 'Could not reach the server'
          }])
          this.thinking.set(false);
        }
      })

    }

    protected clearConversation(): void {
      this.messages.set([])
    }
}
