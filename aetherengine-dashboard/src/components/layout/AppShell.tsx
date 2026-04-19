import type { PropsWithChildren } from "react";

export function AppShell({ children }: PropsWithChildren) {
  return (
    <div className="app-shell">
      <header className="app-shell__header">
        <div>
          <h1 className="app-shell__title">AetherEngine</h1>
          <p className="app-shell__subtitle">
            Realtime multiplayer session orchestration and telemetry toolkit
          </p>
        </div>
        <div className="status-pill">Phase 1 Foundation</div>
      </header>
      <main className="app-shell__content">{children}</main>
    </div>
  );
}

