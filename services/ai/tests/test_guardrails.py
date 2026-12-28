
import pytest

from guardrails.pii_guard import PIIGuard
from guardrails.input_guard import InputGuard
from guardrails.output_guard import OutputGuard

from schemas.classification import (
    Scenario,
    ClassificationResponse
)

from schemas.interpretation import (
    Interpretation,
    InterpretationResponse
)


@pytest.fixture(scope="module")
def pii_guard():
    return PIIGuard()


@pytest.fixture(scope="module")
def input_guard():
    return InputGuard()


@pytest.fixture
def output_guard():
    return OutputGuard()


# ==========================================
# Tests PIIGuard
# ==========================================

def test_anonymize_email(pii_guard):

    result = pii_guard.anonymize(
        "Mon email est test@example.com"
    )

    assert "test@example.com" not in result
    assert "[EMAIL]" in result


def test_anonymize_moroccan_phone(pii_guard):

    result = pii_guard.anonymize(
        "Mon téléphone est +212612345678"
    )

    assert "+212612345678" not in result
    assert "[TELEPHONE]" in result


def test_anonymize_moroccan_cin(pii_guard):

    result = pii_guard.anonymize(
        "Ma CIN est AB123456"
    )

    assert "AB123456" not in result
    assert "[CIN]" in result


def test_preserve_medical_context(pii_guard):

    message = "Une personne saigne abondamment"

    assert pii_guard.anonymize(message) == message


# ==========================================
# Tests InputGuard
# ==========================================

def test_valid_message(input_guard):

    message = "Une personne saigne"

    assert input_guard.validate(message) == message


def test_strip_whitespace(input_guard):

    assert input_guard.validate(
        "   Une personne saigne   "
    ) == "Une personne saigne"


def test_empty_message(input_guard):

    with pytest.raises(ValueError):
        input_guard.validate("")


def test_whitespace_message(input_guard):

    with pytest.raises(ValueError):
        input_guard.validate("   ")


def test_invalid_type(input_guard):

    with pytest.raises(ValueError):
        input_guard.validate(123)


def test_message_too_long(input_guard):

    with pytest.raises(ValueError):
        input_guard.validate("a" * 2001)


def test_sanitize_message(input_guard):

    result = input_guard.sanitize(
        "Ma CIN est AB123456, une personne saigne"
    )

    assert "AB123456" not in result
    assert "[CIN]" in result
    assert "une personne saigne" in result


# ==========================================
# Tests OutputGuard - Classification
# ==========================================

def test_valid_classification(output_guard):

    result = output_guard.validate_classification(
        ClassificationResponse(
            scenario=Scenario.HEMORRAGIE,
            confidence=0.95
        )
    )

    assert result.scenario == Scenario.HEMORRAGIE
    assert result.confidence == 0.95


def test_low_classification_confidence(output_guard):

    result = output_guard.validate_classification(
        ClassificationResponse(
            scenario=Scenario.HEMORRAGIE,
            confidence=0.3
        )
    )

    assert result.scenario == Scenario.INCONNU
    assert result.confidence == 0.0


def test_unknown_classification(output_guard):

    result = output_guard.validate_classification(
        ClassificationResponse(
            scenario=Scenario.INCONNU,
            confidence=0.95
        )
    )

    assert result.scenario == Scenario.INCONNU
    assert result.confidence == 0.0


# ==========================================
# Tests OutputGuard - Interpretation
# ==========================================

def test_valid_interpretation(output_guard):

    result = output_guard.validate_interpretation(
        InterpretationResponse(
            interpretation=Interpretation.OUI,
            confidence=0.95
        )
    )

    assert result.interpretation == Interpretation.OUI
    assert result.confidence == 0.95


def test_low_interpretation_confidence(output_guard):

    result = output_guard.validate_interpretation(
        InterpretationResponse(
            interpretation=Interpretation.OUI,
            confidence=0.4
        )
    )

    assert result.interpretation == Interpretation.INCONNU
    assert result.confidence == 0.0


def test_unknown_interpretation(output_guard):

    result = output_guard.validate_interpretation(
        InterpretationResponse(
            interpretation=Interpretation.INCONNU,
            confidence=0.95
        )
    )

    assert result.interpretation == Interpretation.INCONNU
    assert result.confidence == 0.0


def test_confidence_threshold(output_guard):

    result = output_guard.validate_classification(
        ClassificationResponse(
            scenario=Scenario.HEMORRAGIE,
            confidence=0.7
        )
    )

    assert result.scenario == Scenario.HEMORRAGIE
    assert result.confidence == 0.7
