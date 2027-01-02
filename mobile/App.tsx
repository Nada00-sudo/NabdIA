import React, { useState, useEffect, useRef } from "react";
import {
  Text,
  View,
  ScrollView,
  TextInput,
  ActivityIndicator,
  StatusBar,
  Platform,
} from "react-native";
import { SafeAreaProvider, SafeAreaView } from "react-native-safe-area-context";
import * as SecureStore from "expo-secure-store";
import * as Location from "expo-location";
import type {
  Access,
  Account,
  Active,
  Pending,
  Report,
  Step,
  Summary,
} from "./models/session";
import { request, guidance, ApiError, demo } from "./services/api";
import { Button, styles as s } from "./components/ui";
import { Bilan } from "./screens/Bilan";

type Page =
  "home" | "register" | "login" | "session" | "history" | "report" | "profile";
const storage = "nabdia.account";
const accountStore = {
  get: () => Platform.OS === "web" ? Promise.resolve(null) : SecureStore.getItemAsync(storage),
  set: (value: string) => Platform.OS === "web" ? Promise.resolve() : SecureStore.setItemAsync(storage, value),
  remove: () => Platform.OS === "web" ? Promise.resolve() : SecureStore.deleteItemAsync(storage),
};
export default function App() {
  const [page, go] = useState<Page>("home");
  const [account, setAccount] = useState<Account>();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [active, setActive] = useState<Active>();
  const [step, setStep] = useState<Step>();
  const [pending, setPending] = useState<Pending>();
  const [message, setMessage] = useState("");
  const [gps, setGps] = useState("");
  const [report, setReport] = useState<Report>();
  const [history, setHistory] = useState<Summary[]>([]);
  const [index, setIndex] = useState(0);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const lock = useRef(false);
  const scroll = useRef<ScrollView>(null);
  useEffect(() => {
    scroll.current?.scrollTo({ y: 0, animated: false });
  }, [page, error]);
  useEffect(() => {
    void run(async () => {
      const value = await accountStore.get();
      if (value) {
        const a: Account = JSON.parse(value);
        if (Date.parse(a.expiresAt) > Date.now()) setAccount(a);
        else await accountStore.remove();
      }
    });
  }, []);
  useEffect(() => {
    const expiry = active?.access.expiresAt || account?.expiresAt;
    if (!expiry) return;
    const timer = setTimeout(
      () => {
        void logout();
        setError("Accès expiré. Vous pouvez démarrer une nouvelle session.");
      },
      Math.max(0, Date.parse(expiry) - Date.now()),
    );
    return () => clearTimeout(timer);
  }, [active, account]);
  function reset() {
    setGps("");
    setStep(undefined);
    setPending(undefined);
    setActive(undefined);
    setMessage("");
    setReport(undefined);
    setPassword("");
    setError("");
    go("home");
  }
  async function logout() {
    reset();
    setHistory([]);
    setAccount(undefined);
    setEmail("");
    await accountStore.remove();
  }
  async function run(action: () => Promise<void>) {
    if (lock.current) return;
    lock.current = true;
    setBusy(true);
    setError("");
    try {
      await action();
    } catch (e) {
      if (
        e instanceof ApiError &&
        e.status === 401 &&
        page !== "login" &&
        page !== "register"
      )
        await logout();
      setError(e instanceof Error ? e.message : "Opération impossible.");
    } finally {
      lock.current = false;
      setBusy(false);
    }
  }
  async function auth() {
    if (!email.trim() || password.length < 8)
      throw new Error(
        "Saisissez un e-mail et un mot de passe de 8 caractères minimum.",
      );
    const access = await request<Access>("/api/auth/" + page, undefined, {
      email: email.trim(),
      password,
    });
    const user = { ...access, email: email.trim() };
    await accountStore.set(JSON.stringify(user));
    setAccount(user);
    reset();
  }
  async function start(guest = false) {
    const user = guest ? undefined : account;
    const res = await request<{ id: string; guest: Access }>(
      "/api/sessions",
      user?.token,
      { langue: "fr" },
    );
    setActive({ id: res.id, access: user || res.guest });
    go("session");
  }
  async function locate() {
    try {
      if (!(await Location.requestForegroundPermissionsAsync()).granted) {
        setGps("Accès refusé. Continuez sans GPS.");
        return;
      }
      const { coords } = await Location.getCurrentPositionAsync({
        accuracy: Location.Accuracy.Balanced,
      });
      if (!active) return;
      await request("/api/sessions/" + active.id + "/location", active.access.token, {
        latitude: coords.latitude, longitude: coords.longitude,
      });
      setGps(coords.latitude.toFixed(5) + ", " + coords.longitude.toFixed(5));
    } catch {
      setGps("GPS indisponible. Continuez sans localisation.");
    }
  }
  async function reply(answer: boolean) {
    if (!active || !step?.question) return;
    const next = pending || {
      stepId: step.stepId,
      operationId: Date.now() + "-" + Math.random().toString(36).slice(2),
      question: step.question,
      answer,
    };
    setPending(next);
    if (demo) {
      await request("/api/sessions/" + active.id + "/responses", active.access.token,
        { question: next.question, operationId: next.operationId, answer: next.answer });
    }
    setStep(await guidance(active, "", next));
    setPending(undefined);
  }
  async function show(id: string, token: string) {
    setReport(await request<Report>("/api/sessions/" + id + "/bilan", token));
    go("report");
  }
  async function close() {
    if (!active) return;
    try {
      await request(
        "/api/sessions/" + active.id + "/close",
        active.access.token,
        { scenario: step?.scenario || "INCONNU" },
      );
    } catch (e) {
      if (!(e instanceof ApiError && e.status === 409)) throw e;
    }
    await show(active.id, active.access.token);
  }
  async function list(n: number) {
    setHistory(
      await request<Summary[]>(
        "/api/sessions/history?page=" + n,
        account?.token,
      ),
    );
    setIndex(n);
    go("history");
  }
  return (
    <SafeAreaProvider>
      <SafeAreaView style={{ flex: 1, backgroundColor: "#f2f8f7" }}>
        <StatusBar barStyle="dark-content" />
        <ScrollView
          ref={scroll}
          keyboardShouldPersistTaps="handled"
          contentContainerStyle={{ padding: 22, gap: 18, paddingBottom: 56 }}
        >
          <View
            style={{
              flexDirection: "row",
              alignItems: "center",
              justifyContent: "space-between",
            }}
          >
            <Text style={{ color: "#00695e", fontSize: 26, fontWeight: "900" }}>
              ✚ NabdIA
            </Text>
            <Text style={{ color: "#8b3542", fontWeight: "700" }}>
              {demo ? "DÉMO SIMULÉE" : "PROTOTYPE"}
            </Text>
          </View>
          <Text style={{ color: "#673c42" }}>
            Prototype pédagogique · En cas d’urgence réelle, contactez directement les secours.
          </Text>
          {error !== "" && (
            <Text
              accessibilityRole="alert"
              style={{ color: "#ac2136", fontSize: 16 }}
            >
              {error}
            </Text>
          )}
          {busy && <ActivityIndicator color="#00695e" />}
          <View pointerEvents={busy ? "none" : "auto"} style={{ gap: 16 }}>
            {page === "home" && (
              <>
                <Text style={s.heading}>Démarrer une session</Text>
                <Text style={s.text}>
                  {account
                    ? "Connecté · " + account.email
                    : "Accès invité sans inscription"}
                </Text>
                <Button
                  kind="sos"
                  title="SOS · Démarrer"
                  action={() => run(() => start())}
                />
                {account ? (
                  <>
                    <Button
                      kind="light"
                      title="Continuer en invité"
                      action={() => run(() => start(true))}
                    />
                    <Button
                      title="Mon historique"
                      action={() => run(() => list(0))}
                    />
                    <Button
                      kind="light"
                      title="Mon profil"
                      action={() => go("profile")}
                    />
                  </>
                ) : (
                  <>
                    <Button title="Se connecter" action={() => go("login")} />
                    <Button
                      kind="light"
                      title="Créer un compte"
                      action={() => go("register")}
                    />
                  </>
                )}
              </>
            )}
            {page === "profile" && (
              <>
                <Text style={s.heading}>Mon profil</Text>
                <Text style={s.text}>
                  {account?.email} · {account?.role}
                </Text>
                <Button title="Se déconnecter" action={() => run(logout)} />
              </>
            )}
            {(page === "login" || page === "register") && (
              <>
                <Text style={s.heading}>
                  {page === "login" ? "Connexion" : "Créer un compte"}
                </Text>
                <TextInput
                  style={s.input}
                  autoCapitalize="none"
                  autoComplete="email"
                  keyboardType="email-address"
                  value={email}
                  placeholder="Adresse e-mail"
                  onChangeText={setEmail}
                />
                <TextInput
                  style={s.input}
                  secureTextEntry
                  value={password}
                  placeholder="Mot de passe · 8 caractères min."
                  onChangeText={setPassword}
                />
                <Button
                  title={page === "login" ? "Se connecter" : "Créer mon compte"}
                  action={() => run(auth)}
                />
              </>
            )}
            {page === "session" && active && (
              <>
                <Text style={s.heading}>Session en cours</Text>
                {!step ? (
                  <>
                    <TextInput
                      style={s.input}
                      placeholder="Décrivez la simulation"
                      multiline
                      maxLength={500}
                      value={message}
                      onChangeText={setMessage}
                    />
                    <Button
                      title="Lancer le guidage"
                      action={() =>
                        run(async () => {
                          if (!demo && !message.trim())
                            throw new Error("Décrivez la situation fictive.");
                          setStep(await guidance(active, message));
                        })
                      }
                    />
                  </>
                ) : (
                  <>
                    {step.simulated && <Text style={s.text}>Fiche fictive de démonstration</Text>}
                    {step.error && <Text accessibilityRole="alert" style={{ color: "#ac2136" }}>
                      {step.error}. En cas d’urgence réelle, contactez directement les secours.
                    </Text>}
                    {step.consigne && (
                      <Text style={s.text}>{step.consigne}</Text>
                    )}
                    {step.done ? (
                      <Text style={s.text}>{step.error ? "Guidage interrompu" : "Guidage terminé"}</Text>
                    ) : (
                      <>
                        <Text style={s.heading}>{step.question}</Text>
                        {pending ? (
                          <Button
                            title="Réessayer la même réponse"
                            action={() => run(() => reply(pending.answer))}
                          />
                        ) : (
                          <>
                            <Button
                              title="Oui"
                              action={() => run(() => reply(true))}
                            />
                            <Button
                              kind="light"
                              title="Non"
                              action={() => run(() => reply(false))}
                            />
                          </>
                        )}
                      </>
                    )}
                  </>
                )}
                <View style={s.card}>
                  <Text style={s.text}>
                    {gps || "Position facultative : le bouton enregistre les coordonnées dans le bilan, sans les transmettre à l’IA."}
                  </Text>
                  <Button
                    kind="light"
                    title="Enregistrer ma position"
                    action={() => run(locate)}
                  />
                </View>
                <Button
                  kind="light"
                  title="Clôturer et voir le bilan"
                  action={() => run(close)}
                />
              </>
            )}
            {page === "history" && (
              <>
                <Text style={s.heading}>Mon historique</Text>
                {!history.length && (
                  <Text style={s.text}>Aucune session sur cette page.</Text>
                )}
                {history.map((h) => (
                  <Button
                    key={h.id}
                    kind="light"
                    title={
                      h.scenario.replace(/_/g, " ") +
                      " · " +
                      new Date(h.startedAt).toLocaleString()
                    }
                    action={() => run(() => show(h.id, account!.token))}
                  />
                ))}
                {index > 0 && (
                  <Button
                    title="Précédent"
                    action={() => run(() => list(index - 1))}
                  />
                )}
                {history.length === 20 && (
                  <Button
                    title="Suivant"
                    action={() => run(() => list(index + 1))}
                  />
                )}
              </>
            )}
            {page === "report" && report && (
              <>
                <Bilan report={report} />
                {!active && (
                  <Button
                    title="Retour à l’historique"
                    action={() => go("history")}
                  />
                )}
              </>
            )}
            {page !== "home" && page !== "session" && (
              <Button title="Accueil" kind="light" action={reset} />
            )}
          </View>
        </ScrollView>
      </SafeAreaView>
    </SafeAreaProvider>
  );
}
