export type Access = { token: string; expiresAt: string; role: string };
export type Account = Access & { email: string };
export type Summary = {
  id: string;
  startedAt: string;
  endedAt: string | null;
  status: string;
  scenario: string;
};
export type Report = {
  session: Summary;
  responses: { question: string; answer: boolean; recordedAt: string }[];
};
export type Active = { id: string; access: Access };
export type Step = {
  sessionId: string;
  scenario: string;
  stepId: string | number;
  question?: string;
  consigne?: string;
  done: boolean;
  protocolId?: number;
  version?: number;
};
export type Pending = {
  operationId: string;
  answer: boolean;
  question: string;
  stepId: string | number;
};
