import sys, zipfile
for path in sys.argv[1:]:
    with zipfile.ZipFile(path, 'a') as z:
        if 'log/' not in z.namelist():
            entry = zipfile.ZipInfo('log/')
            entry.create_system = 3
            entry.external_attr = (0o40755 << 16) | 0x10
            z.writestr(entry, b'')
    with zipfile.ZipFile(path) as z:
        assert z.getinfo('log/').is_dir()
        assert z.testzip() is None
