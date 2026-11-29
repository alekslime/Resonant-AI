"""Tests for the spoken app commands. Run from agent/:  python -m unittest test_voice_commands"""
import unittest

from voice_commands import Commands, is_quiz_request

PROFILE = {"do": "open", "to": "profile"}


class QuizRequestTest(unittest.TestCase):
    def setUp(self) -> None:
        self.c = Commands()

    def test_test_me_makes_a_quiz_and_keeps_what_was_said(self) -> None:
        for text in ["test me", "Test me!", "ok, test me on cells please", "Me testo.", "me testo sulle cellule"]:
            with self.subTest(text=text):
                command = self.c.parse(text)
                self.assertEqual(command["do"], "quiz")
                self.assertEqual(command["to"], "generate")
                self.assertEqual(command["id"], text.strip())

    def test_albanian_with_the_accent_counts(self) -> None:
        for text in ["Më testo", "më testo!", "ju lutem më testo mua"]:
            with self.subTest(text=text):
                self.assertTrue(is_quiz_request(text))
                self.assertEqual(self.c.parse(text)["do"], "quiz")

    def test_the_spoken_quiz_phrases_are_left_alone(self) -> None:
        for text in ["quiz me", "start a quiz", "give me a quiz", "let's do a quiz"]:
            with self.subTest(text=text):
                command = self.c.parse(text)
                self.assertTrue(command is None or command.get("do") != "quiz")

    def test_other_sentences_with_test_in_them_are_not_a_quiz(self) -> None:
        for text in ["how do I test my code", "what is a latest test", "contest me"]:
            with self.subTest(text=text):
                command = self.c.parse(text)
                self.assertTrue(command is None or command.get("do") != "quiz")


class ProfileCommandTest(unittest.TestCase):
    def setUp(self) -> None:
        self.c = Commands()

    def test_plain_keywords_open_the_profile(self) -> None:
        for text in ["profile", "my profile", "open my profile", "show me the profile screen",
                     "go to profile", "my progress", "show my progress", "stats", "my stats",
                     "open statistics", "account", "take me to my account", "Profile, please"]:
            with self.subTest(text=text):
                self.assertEqual(self.c.parse(text), PROFILE)

    def test_how_am_i_doing_opens_the_profile(self) -> None:
        for text in ["how am I doing", "How am I doing?", "hey resonant, how am i going"]:
            with self.subTest(text=text):
                self.assertEqual(self.c.parse(text), PROFILE)

    def test_gate_lets_every_profile_phrase_through(self) -> None:
        for text in ["profile", "my progress", "show my stats", "how am i doing", "open account"]:
            with self.subTest(text=text):
                self.assertTrue(self.c.might_be_command(text))

    def test_longer_questions_are_not_profile_commands(self) -> None:
        for text in ["what is my progress in binary search", "explain statistics to me",
                     "what are you doing"]:
            with self.subTest(text=text):
                self.assertNotEqual(self.c.parse(text), PROFILE)

    def test_the_router_can_answer_profile(self) -> None:
        self.assertEqual(self.c.from_intent({"intent": "profile"}), PROFILE)

    def test_router_prompt_knows_about_the_profile(self) -> None:
        system = self.c.router_messages("show me my progress")[0]["content"]
        self.assertIn("profile", system)

    def test_existing_commands_still_work(self) -> None:
        self.assertEqual(self.c.parse("settings"), {"do": "open", "to": "settings"})
        self.assertEqual(self.c.parse("go back"), {"do": "back"})
        self.assertEqual(self.c.parse("home"), {"do": "open", "to": "home"})
        self.assertEqual(self.c.parse("lessons"), {"do": "open", "to": "lessons"})
        self.assertIsNone(self.c.parse("what is photosynthesis"))


if __name__ == "__main__":
    unittest.main()
