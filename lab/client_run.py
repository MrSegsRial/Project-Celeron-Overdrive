"""Local Java 8 launch layout documented in lab/SURVIVAL.md."""
from pathlib import Path

def client(src,d,flags,jars):
    jars.append(Path(__file__).resolve().parents[1]/'build/lab/client-observer.jar')
    (d/'options.txt').write_text('version:1343\nrenderDistance:6\nmaxFps:30\nfancyGraphics:false\nenableVsync:false\nmipmapLevels:0\ndifficulty:0\n')
    cp=f"{src}/client.jar:{src}/f59/forge-1.12.2-14.23.5.2859-universal.jar:{src}/cli/*"
    return ['java',*flags,'-Dlab.disposable=true','-Djava.library.path='+str(src/'natives'),
            '-cp',cp,'net.minecraft.launchwrapper.Launch','--tweakClass','net.minecraftforge.fml.common.launcher.FMLTweaker',
            '--version','1.12.2','--gameDir',str(d),'--assetsDir',str(src/'assets'),'--assetIndex','1.12',
            '--accessToken','0','--username','Dev','--userProperties','{}']
