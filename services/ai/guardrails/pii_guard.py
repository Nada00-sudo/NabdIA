
from presidio_analyzer import (
    AnalyzerEngine,
    Pattern,
    PatternRecognizer
)
from presidio_analyzer.nlp_engine import NlpEngineProvider
from presidio_anonymizer import AnonymizerEngine
from presidio_anonymizer.entities import OperatorConfig


class PIIGuard:

    def __init__(self):

        # Configuration du modèle linguistique français
        configuration = {
            "nlp_engine_name": "spacy",
            "models": [
                {
                    "lang_code": "fr",
                    "model_name": "fr_core_news_md"
                }
            ]
        }

        provider = NlpEngineProvider(
            nlp_configuration=configuration
        )

        nlp_engine = provider.create_engine()

        # Moteur de détection des données personnelles
        self.analyzer = AnalyzerEngine(
            nlp_engine=nlp_engine,
            supported_languages=["fr"]
        )

        # Détection des numéros de téléphone marocains
        phone_pattern = Pattern(
            name="moroccan_phone",
            regex=r"(?<!\w)(?:\+212|00212|0)[\s.-]*[567](?:[\s.-]*\d){8}(?!\w)",
            score=0.85
        )

        phone_recognizer = PatternRecognizer(
            supported_entity="PHONE_NUMBER",
            supported_language="fr",
            patterns=[phone_pattern]
        )

        self.analyzer.registry.add_recognizer(
            phone_recognizer
        )

        # Détection des CIN marocaines
        cin_pattern = Pattern(
            name="moroccan_cin",
            regex=r"\b[A-Z]{1,2}\s?\d{5,6}\b",
            score=0.7
        )

        cin_recognizer = PatternRecognizer(
            supported_entity="MA_CIN",
            supported_language="fr",
            patterns=[cin_pattern],
            context=[
                "cin",
                "identité",
                "carte nationale"
            ]
        )

        self.analyzer.registry.add_recognizer(
            cin_recognizer
        )

        # Moteur d'anonymisation
        self.anonymizer = AnonymizerEngine()

    def anonymize(self, text: str) -> str:

        # Détection des données personnelles
        results = self.analyzer.analyze(
            text=text,
            language="fr",
            entities=[
                "PERSON",
                "PHONE_NUMBER",
                "EMAIL_ADDRESS",
                "IBAN_CODE",
                "CREDIT_CARD",
                "MA_CIN"
            ]
        )

        # Remplacement des données personnelles
        anonymized = self.anonymizer.anonymize(
            text=text,
            analyzer_results=results,
            operators={
                "PERSON": OperatorConfig(
                    "replace",
                    {"new_value": "[PERSONNE]"}
                ),
                "PHONE_NUMBER": OperatorConfig(
                    "replace",
                    {"new_value": "[TELEPHONE]"}
                ),
                "EMAIL_ADDRESS": OperatorConfig(
                    "replace",
                    {"new_value": "[EMAIL]"}
                ),
                "MA_CIN": OperatorConfig(
                    "replace",
                    {"new_value": "[CIN]"}
                ),
                "IBAN_CODE": OperatorConfig(
                    "replace",
                    {"new_value": "[IBAN]"}
                ),
                "CREDIT_CARD": OperatorConfig(
                    "replace",
                    {"new_value": "[CARTE_BANCAIRE]"}
                ),
                "DEFAULT": OperatorConfig(
                    "replace",
                    {"new_value": "[DONNEE_PERSONNELLE]"}
                )
            }
        )

        return anonymized.text
