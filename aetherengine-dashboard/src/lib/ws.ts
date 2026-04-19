import { Client } from "@stomp/stompjs";

export interface RealtimeSubscription {
  unsubscribe: () => void;
}

export class RealtimeClient {
  private readonly client: Client;
  private connectionPromise: Promise<void> | null = null;

  constructor() {
    this.client = new Client({
      brokerURL: (import.meta.env.VITE_WS_BASE_URL as string | undefined) ?? "ws://localhost:8080/ws",
      reconnectDelay: 5000
    });
  }

  connect(): Promise<void> {
    if (this.client.connected) {
      return Promise.resolve();
    }

    if (this.connectionPromise) {
      return this.connectionPromise;
    }

    this.connectionPromise = new Promise<void>((resolve, reject) => {
      this.client.onConnect = () => resolve();
      this.client.onStompError = (frame) => reject(new Error(frame.headers.message ?? "STOMP connection failed"));
      this.client.onWebSocketError = () => reject(new Error("WebSocket connection failed"));
      this.client.activate();
    });

    return this.connectionPromise;
  }

  subscribe(topic: string, onMessage: (payload: unknown) => void): RealtimeSubscription {
    const subscription = this.client.subscribe(topic, (message) => {
      onMessage(JSON.parse(message.body));
    });

    return {
      unsubscribe: () => subscription.unsubscribe()
    };
  }

  disconnect(): void {
    this.connectionPromise = null;
    void this.client.deactivate();
  }
}

export function createRealtimeClient(): RealtimeClient {
  return new RealtimeClient();
}
