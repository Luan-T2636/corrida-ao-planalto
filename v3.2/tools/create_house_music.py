from pathlib import Path
scope={"__file__":str(Path(__file__).with_name("create_music.py"))}
source=Path(scope["__file__"]).read_text().split("\ncompose(")[0]
exec(compile(source,"create_music.py","exec"),scope)
scope["compose"]("casa-branca",120,[52,55,53,50])
