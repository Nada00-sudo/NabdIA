import { Platform } from "react-native";
import type { Active, Step, Pending } from "../models/session";
const base =
  process.env.EXPO_PUBLIC_API_URL ||
  (Platform.OS === "android"
    ? "http://10.0.2.2:8081"
    : "http://localhost:8081");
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
  const timeout = setTimeout(() => controller.abort(), 15000);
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
  const step = await request<Step>(
    p ? "/ai/next-step" : "/ai/message",
    s.access.token,
    {
      sessionId: s.id,
      ...(p
        ? { operationId: p.operationId, stepId: p.stepId, answer: p.answer }
        : { message, langue: "fr" }),
    },
  );
  if (
    step.sessionId !== s.id ||
    typeof step.done !== "boolean" ||
    !step.scenario ||
    (!step.done && (!step.question || step.stepId == null)) ||
    ((step.consigne || step.question) && (!step.protocolId || !step.version))
  )
    throw new Error("Étape non vérifiable. Guidage interrompu.");
  return step;
}
