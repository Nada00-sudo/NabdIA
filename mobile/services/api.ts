import { Platform } from "react-native";
import type { Active, Step, Pending } from "../models/session";
const base =
  process.env.EXPO_PUBLIC_API_URL ||
  (Platform.OS === "web" ? "" : Platform.OS === "android"
    ? "http://10.0.2.2:8080"
    : "http://localhost:8080");
export const demo = process.env.EXPO_PUBLIC_DEMO === "1";
export class ApiError extends Error {
  constructor(
    public status: number,
    message: string,
  ) {
    super(message);
  }
}
export async function request<T>(
  path: string,
  token?: string,
  data?: unknown,
): Promise<T> {
  const controller = new AbortController();
  const timeout = setTimeout(() => controller.abort(), 145000);
  try {
    const r = await fetch(base + path, {
      method: data === undefined ? "GET" : "POST",
      signal: controller.signal,
      headers: {
        "Content-Type": "application/json",
        ...(token ? { Authorization: "Bearer " + token } : {}),
      },
      body: JSON.stringify(data),
    });
    if (!r.ok)
      throw new ApiError(
        r.status,
        (
          {
            400: "Vérifiez les champs saisis.",
            401: token ? "Session expirée." : "Identifiants incorrects.",
            403: "Accès refusé.",
            409: "Adresse déjà utilisée ou session déjà terminée.",
          } as Record<number, string>
        )[r.status] || "Service indisponible. Réessayez.",
      );
    return await r.json();
  } catch (e) {
    if (e instanceof ApiError) throw e;
    throw new Error("Connexion impossible. Vérifiez le réseau et le serveur.");
  } finally {
    clearTimeout(timeout);
  }
}
export async function guidance(
  s: Active,
  message: string,
  p?: Pending,
): Promise<Step> {
  if (demo)
    return {
      sessionId: s.id,
      stepId: 1,
      scenario: "INCONNU",
      done: !!p,
      question: "Le bouton de démonstration est-il visible ?",
    };
  type WireStep = {
    session_id: string; scenario: string; current_step: number | null;
    question: string | null; instruction: string | null; finished: boolean;
    protocol_id: number | null; protocol_version: number | null;
    protocol_status: string | null; error: string | null;
  };
  const wire = await request<WireStep>(
    "/api/sessions/" + s.id + "/guidance" + (p ? "/next" : ""),
    s.access.token,
    p ? { operationId: p.operationId, currentStep: Number(p.stepId), answer: p.answer } : { message },
  );
  if (wire.session_id !== s.id || typeof wire.finished !== "boolean" || !wire.scenario ||
      (!wire.finished && (!wire.question || !wire.current_step)) ||
      ((wire.instruction || wire.question) &&
       (!wire.protocol_id || !wire.protocol_version ||
        !["TEST", "VALIDATED"].includes(wire.protocol_status || ""))))
    throw new Error("Étape non vérifiable. Guidage interrompu.");
  return { sessionId: wire.session_id, scenario: wire.scenario,
    stepId: wire.current_step ?? 0, question: wire.question ?? undefined,
    consigne: wire.instruction ?? undefined, done: wire.finished,
    protocolId: wire.protocol_id ?? undefined, version: wire.protocol_version ?? undefined,
    error: wire.error ?? undefined, simulated: wire.protocol_status === "TEST" };
}
