import sys
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import start_dev


class DevelopmentEnvironmentTest(unittest.TestCase):
    def config(self, changes=""):
        text = '''[api]
enabled = true
port = 54321
[db]
port = 54322
[db.pooler]
enabled = false
port = 54329
[studio]
enabled = true
port = 54323
[local_smtp]
enabled = true
port = 54324
[analytics]
enabled = false
port = 54327
'''
        return changes(text) if changes else text

    def read(self, text, base=None):
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory) / 'config.toml'
            path.write_text(text)
            result = start_dev.configured_ports(path, base)
            self.assertEqual(path.read_text(), text)
            return result

    def test_reads_actual_ports_and_excludes_disabled_services(self):
        ports = self.read(self.config())
        self.assertEqual(ports, dict(api=54321, db=54322, studio=54323, local_smtp=54324))

    def test_custom_ports_need_no_base_argument(self):
        ports = self.read(self.config(lambda text: text.replace('5432', '4432')))
        self.assertEqual(ports['api'], 44321)
        self.assertEqual(ports['local_smtp'], 44324)

    def test_explicit_base_validates_instead_of_overriding(self):
        self.assertEqual(self.read(self.config(), 54320)['api'], 54321)
        with self.assertRaisesRegex(RuntimeError, 'no coincide'):
            self.read(self.config(), 45320)

    def test_invalid_or_duplicate_ports_are_rejected(self):
        for value in ('true', '80', '65536', '54322'):
            with self.subTest(value=value), self.assertRaises(RuntimeError):
                self.read(self.config(lambda text: text.replace('port = 54321', f'port = {value}')))

    def test_required_service_must_be_enabled(self):
        with self.assertRaisesRegex(RuntimeError, 'Activa'):
            self.read(self.config(lambda text: text.replace('[api]\nenabled = true', '[api]\nenabled = false')))

    def test_enabled_pooler_is_checked(self):
        ports = self.read(self.config(lambda text: text.replace('[db.pooler]\nenabled = false', '[db.pooler]\nenabled = true')))
        self.assertEqual(ports['pooler'], 54329)

    def test_adb_on_path_has_priority(self):
        with patch('start_dev.shutil.which', return_value='/sdk/adb'):
            self.assertEqual(start_dev.find_adb(), '/sdk/adb')

    def test_adb_found_in_configured_sdk(self):
        with tempfile.TemporaryDirectory() as directory:
            adb = Path(directory) / 'platform-tools' / ('adb.exe' if start_dev.os.name == 'nt' else 'adb')
            adb.parent.mkdir()
            adb.touch()
            with patch('start_dev.shutil.which', return_value=None), patch.dict('os.environ', {'ANDROID_HOME': directory}):
                self.assertEqual(start_dev.find_adb(), str(adb))


if __name__ == '__main__':
    unittest.main()
