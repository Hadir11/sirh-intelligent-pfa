import os
import sys
import unittest

# Make services importable when running from tests/
sys.path.insert(0, os.path.dirname(os.path.dirname(__file__)))

from services.chatbot_service import analyser_question
from services.rag_service import get_chroma_collection


class ChatbotRagTests(unittest.TestCase):
    def test_chroma_indexed(self):
        self.assertGreater(get_chroma_collection().count(), 0)

    def test_personal_intents_not_rag(self):
        cases = [
            ("Quel est mon poste actuel ?", "mon_poste"),
            ("Quelles sont mes compétences ?", "mes_competences"),
            ("Quelles compétences me manquent ?", "competences_manquantes"),
            ("Qui est mon manager ?", "mon_manager"),
            ("Quelle est mon équipe ?", "mon_equipe"),
            ("Quel est mon grade ?", "mon_grade"),
            ("Quel est mon salaire ?", "mon_grade"),
            ("Quelles formations me sont recommandées ?", "competences_manquantes"),
        ]
        for question, expected in cases:
            r = analyser_question(question)
            self.assertEqual(r["type"], expected, (question, r))
            self.assertIsNone(r["reponse"])
            self.assertGreaterEqual(r["confidence"], 85)

    def test_rag_policy_questions(self):
        cases = [
            "Combien de jours de congés ai-je ?",
            "Comment demander un congé ?",
            "Quelle est la politique de télétravail ?",
            "Quelles formations sont disponibles ?",
            "Quels sont les avantages sociaux ?",
        ]
        for question in cases:
            r = analyser_question(question)
            self.assertEqual(r["type"], "rag", (question, r))
            self.assertTrue(r["reponse"] and len(r["reponse"]) > 50, (question, r))
            self.assertTrue(r["sources"], (question, r))
            self.assertGreaterEqual(r["confidence"], 40)

    def test_unknown_fallback(self):
        r = analyser_question("Qui a gagné la coupe du monde 1998 ?")
        self.assertIn(r["type"], ("inconnu", "rag"))
        self.assertIn("confidence", r)


if __name__ == "__main__":
    unittest.main()
