
// ---------- INTERFACES TO SERVER COMMUNICATION ----------
export interface Source {
  document: string;
  page: number;
}

export interface ChatRequest {
  question: string;
}

export interface ChatResponse {
  answer: string;
  sources: Source[];
}

// --------------------------------------------------------

// Describes what the user sees on the page
export interface Message {
  role: 'user' | 'assistant';
  text: string;
  sources?: Source[];
}
