import { Pressable, Text, StyleSheet } from "react-native";
export function Button({
  title,
  action,
  kind = "primary",
}: {
  title: string;
  action: () => void;
  kind?: "primary" | "light" | "sos";
}) {
  return (
    <Pressable
      accessibilityRole="button"
      onPress={action}
      style={({ pressed }) => [
        styles.button,
        {
          opacity: pressed ? 0.65 : 1,
          backgroundColor:
            kind === "light"
              ? "#e0efee"
              : kind === "sos"
                ? "#bf3349"
                : "#00695e",
        },
      ]}
    >
      <Text
        style={{
          color: kind === "light" ? "#104a47" : "white",
          fontWeight: "700",
          fontSize: 17,
          textAlign: "center",
        }}
      >
        {title}
      </Text>
    </Pressable>
  );
}
export const styles = StyleSheet.create({
  button: {
    minHeight: 56,
    padding: 16,
    borderRadius: 16,
    justifyContent: "center",
  },
  heading: {
    fontSize: 29,
    fontWeight: "800",
    color: "#10383b",
    lineHeight: 36,
  },
  text: { fontSize: 17, lineHeight: 25, color: "#34595d" },
  card: { backgroundColor: "white", padding: 19, borderRadius: 20, gap: 14 },
  input: {
    padding: 15,
    borderWidth: 1,
    borderColor: "#a7c8c4",
    borderRadius: 14,
    fontSize: 17,
    color: "#10383b",
    backgroundColor: "white",
  },
});
