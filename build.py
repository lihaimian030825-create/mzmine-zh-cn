"""Build with a JDK 26 or the Eclipse compiler and the official Windows portable runtime."""
from pathlib import Path
import argparse, subprocess, tempfile, zipfile, os, shutil
ROOT = Path(__file__).resolve().parent
def main():
    cli = argparse.ArgumentParser(description=__doc__)
    cli.add_argument('mzmine', type=Path, help='path to the 4.12.1 Windows portable directory')
    cli.add_argument('--ecj', type=Path, help='optional path to ecj-3.46.0.jar')
    cli.add_argument('--test', action='store_true', help='run JavaFX control tests on an interactive Windows desktop')
    args = cli.parse_args()
    mz = args.mzmine.resolve()
    fx = sorted((mz/'app').glob('javafx-*-win.jar'))
    if not fx:
        cli.error("No JavaFX files. Check the path to the extracted Windows application.")
    java = str(mz/'runtime/bin/java.exe')
    if args.ecj:
        command = [java,'-jar',str(args.ecj.resolve()),'-21']
    else:
        if not shutil.which('javac'):
            cli.error('Use JDK 26 or pass --ecj <path>.')
        command = ['javac','--release','21']
    data = (ROOT/'zh.tsv').read_text(encoding='utf-8-sig').splitlines()
    seen = set()
    for row in data:
        key, value = row.split('\t')
        normalized = ' '.join(key.casefold().split())
        if not normalized or not value.strip() or normalized in seen:
            raise ValueError('Invalid key or duplicate: '+key)
        seen.add(normalized)
    with tempfile.TemporaryDirectory() as temp:
        dest = Path(temp)
        cp = os.pathsep.join(map(str, fx))
        subprocess.run([*command,'-proc:none','-encoding','UTF-8','-cp',cp,'-d',temp,
                        'ZhView.java','Install.java','Probe.java'],cwd=ROOT,check=True)
        (dest/'zh.tsv').write_bytes(('\n'.join(data)+'\n').encode('utf-8'))
        if args.test:
            subprocess.run([java,'-cp',temp+os.pathsep+cp,'zh.Probe'],cwd=dest,check=True,timeout=40)
        with zipfile.ZipFile(dest/'zh-ui.jar','w') as z:
            files = [dest/'zh.tsv',dest/'zh/Install.class',*sorted((dest/'zh').glob('ZhView*.class'))]
            for f in files:
                z.writestr(zipfile.ZipInfo(f.relative_to(dest).as_posix()), f.read_bytes(),
                           compress_type=zipfile.ZIP_DEFLATED, compresslevel=9)
        (ROOT/'zh-ui.jar').write_bytes((dest/'zh-ui.jar').read_bytes())
    print('Built zh-ui.jar with',len(seen),'entries.')
if __name__ == '__main__':
    main()
