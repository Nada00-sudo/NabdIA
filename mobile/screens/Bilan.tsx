import { Text, View } from "react-native";
import { styles as s } from "../components/ui";
import type { Report } from "../models/session";
export function Bilan({ report }: { report: Report }) {
  const { session, responses } = report;
  const start = new Date(session.startedAt);
  const end = session.endedAt ? new Date(session.endedAt) : null;
  return (
    <>
      <Text style={s.heading}>Bilan de session</Text>
      <View style={s.card}>
        <Text style={s.text}>{session.scenario.replace(/_/g, " ")}</Text>
        {session.latitude != null && session.longitude != null &&
          <Text style={s.text}>Position · {session.latitude.toFixed(5)}, {session.longitude.toFixed(5)}</Text>}
        <Text style={s.text}>Début · {start.toLocaleString()}</Text>
        <Text style={s.text}>
          {end
            ? "Fin · " +
              end.toLocaleString() +
              " · " +
              Math.round((+end - +start) / 1000) +
              " s"
            : "Session en cours"}
        </Text>
      </View>
      <Text style={s.text}>{responses.length} réponse(s)</Text>
      {responses.map((r, i) => (
        <View key={i} style={s.card}>
          <Text style={s.text}>{r.question}</Text>
          <Text>
            {r.answer ? "Oui" : "Non"} ·{" "}
            {new Date(r.recordedAt).toLocaleTimeString()}
          </Text>
        </View>
      ))}
    </>
  );
}
