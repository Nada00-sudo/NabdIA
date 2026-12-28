
from guardrails.pii_guard import PIIGuard


class InputGuard:

    MAX_LENGTH = 2000

    def __init__(self):
        self.pii_guard = PIIGuard()

    def validate(self, message: str) -> str:

        # Vérifier le type du message
        if not isinstance(message, str):
            raise ValueError(
                "Le message doit être une chaîne de caractères"
            )

        # Nettoyer les espaces inutiles
        message = message.strip()

        # Vérifier si le message est vide
        if not message:
            raise ValueError(
                "Le message ne peut pas être vide"
            )

        # Vérifier la longueur maximale
        if len(message) > self.MAX_LENGTH:
            raise ValueError(
                "Le message dépasse la longueur maximale autorisée"
            )

        return message

    def sanitize(self, message: str) -> str:

        # Validation du message
        validated_message = self.validate(message)

        # Anonymisation des données personnelles
        sanitized_message = self.pii_guard.anonymize(
            validated_message
        )

        return sanitized_message
