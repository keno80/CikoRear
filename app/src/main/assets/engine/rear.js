// Folia engine host. Keep the existing adaptations and add separately pinned upstream styles.
import {Bo as requireReact} from './assets/lucide-icons-BUtjWtyt.js';
import {br as requireDOM,pt as upstreamVisualizers,_t as entryFor,Cr as useTranslation} from './assets/noLyricLines-BKI3KXEv.js';
import {ct as motionValue} from './assets/motionSignals-Bz-B0jGP.js';
import {t as VisualizerRenderer} from './assets/VisualizerRenderer-Czg1ovtt.js';
import {t as backgrounds,i as backgroundFor} from './assets/registry-B9L3VfMo.js';
import {r as visualizerSettings} from './assets/useVisualizerSettingsStore-BZXY1lZ9.js';
import {updateRearLayout,scaleFor} from './rear-typography.js';
import {PlaybackClock} from './playback-clock.js';
import {makeCoverBackdrop} from './cover-backdrop.js';
import {presentationFor} from './presentation.js';
import {lyricGraphemes} from './lyric-graphemes.js';
import './sonnet-reading.js';
import {addedStyles,UpstreamStyle,AddedParameters} from './upstream-styles.js';

const React=requireReact(), DOM=requireDOM(), h=React.createElement;
const CoverBackdrop=makeCoverBackdrop(React);
const visualizers=[...upstreamVisualizers.filter(entry=>entry.mode!=='cappella'),...addedStyles];
const expected=['cadenza','claddagh','classic','diorama','fume','hanabi','lumiere','monet','nebbia','partita','pendolo','sonnet','still','tempera','tilt'];
const discovered=visualizers.map(e=>e.mode).sort();
if(JSON.stringify(discovered)!==JSON.stringify(expected)) throw Error('Folia engine registry is incomplete');
const notify=(method,...args)=>(window.FoliaBridge??window.parent.FoliaBridge)?.[method]?.(...args);
window.addEventListener('error',e=>notify('error',String(e.error?.stack??e.message)));
window.addEventListener('unhandledrejection',e=>notify('error',String(e.reason?.stack??e.reason)));
const clock=motionValue(0), zero=motionValue(0), spectrum=motionValue(new Uint8Array(128));
const audioBands={bass:zero,lowMid:zero,mid:zero,vocal:zero,treble:zero,spectrum};
const defaultSettings=visualizerSettings.getState();
const defaults=Object.fromEntries(visualizers.map(e=>[e.mode,defaultSettings[e.mode+'Tuning']]).filter(([,v])=>v));
let snapshot=null, listener=()=>{}, active=true,trackMetaSig='',trackCover=undefined,lineSignature='',settingsSignature='',tuningsSignature='',presTrack=null,presStyle='',presLines=[];
function stableSnapshot(value){
  if(value.track){
    const t=value.track,lineKey=JSON.stringify(t.lines);
    const metaSig=`${t.id}\0${t.title}\0${t.artist}\0${t.duration}\0${t.liveText?1:0}`;
    if(metaSig===trackMetaSig&&t.cover===trackCover&&lineKey===lineSignature&&snapshot?.track)value={...value,track:snapshot.track};
    else {
      if(lineKey===lineSignature&&snapshot?.track)value={...value,track:{...t,lines:snapshot.track.lines}};
      trackMetaSig=metaSig;trackCover=t.cover;lineSignature=lineKey;
    }
  }
  if(value.settings){
    const signature=JSON.stringify(value.settings);
    if(signature===settingsSignature&&snapshot?.settings)value={...value,settings:snapshot.settings};
    else {
      const nextTuningsSig=JSON.stringify(value.settings.tunings??{});
      if(nextTuningsSig===tuningsSignature&&snapshot?.settings?.tunings)value={...value,settings:{...value.settings,tunings:snapshot.settings.tunings}};
      else tuningsSignature=nextTuningsSig;
      settingsSignature=signature;
    }
  }
  const next={...snapshot,...value};
  const nextStyle=next.settings?.style??'';
  if(next.track!==presTrack||nextStyle!==presStyle){
    presTrack=next.track;presStyle=nextStyle;presLines=presentationFor(next.track,nextStyle);
  }
  next.presentationLines=presLines;
  return next;
}
window.FoliaRender={
  accept(value){snapshot=stableSnapshot(value);window.foliaFrameRate=snapshot.settings.fps||30;window.__foliaInAod=!!snapshot.settings.aod;updateRearLayout(snapshot);listener(snapshot)},
  power(value){if(active===value)return;active=value;window.dispatchEvent(new CustomEvent('folia-power',{detail:value}))},
  controls(value){window.dispatchEvent(new CustomEvent('folia-controls',{detail:value}))},
  registry(){return {styles:discovered,backgrounds:backgrounds.map(e=>e.mode)}},
  inspect(){const lines=snapshot?.presentationLines??[],index=findLine(lines,clock.get());return {time:clock.get(),style:snapshot?.settings.style,trackId:snapshot?.track.id,currentLineIndex:index,currentText:lines[index]?.fullText,currentWords:lines[index]?.words?.map(word=>word.text).join(''),presentation:lines.map(line=>({text:line.fullText,metadata:!!line.metadata})),layout:window.FoliaLayout.inspect()}},
};
window.addEventListener('message',e=>{if(e.origin!==location.origin||e.source!==window.parent)return;if(e.data?.type==='folia-state')window.FoliaRender.accept(e.data.value);if(e.data?.type==='folia-active')window.FoliaRender.power(e.data.value);if(e.data?.type==='folia-controls')window.FoliaRender.controls(e.data.value);if(e.data?.type==='folia-music-bg'){const d=typeof e.data.value==='string'?e.data.value:(typeof e.data.data==='string'?e.data.data:'');window.__foliaMusicBgData=d;window.dispatchEvent(new CustomEvent('folia-music-bg',{detail:d}))}});
window.parent.postMessage({type:'folia-boot'},location.origin);
const theme={name:'Folia Night',backgroundColor:'#0b1020',primaryColor:'#e5e8f0',accentColor:'#e8be59',secondaryColor:'#7896b2',fontStyle:'serif',animationIntensity:'normal',fontWeight:500};
const icons={previous:'M5 4h2v16H5z M19 4v16L8 12z',next:'M17 4h2v16h-2z M5 4l11 8-11 8z',play:'M7 3l14 9-14 9z',pause:'M6 4h4v16H6z M14 4h4v16h-4z'};
function icon(name){return h('svg',{viewBox:'0 0 24 24','aria-hidden':true},h('path',{d:icons[name]}))}
function action(name,value=0){notify('control',name,value)}
function findLine(lines,time){let lo=0,hi=lines.length;while(lo<hi){const mid=(lo+hi)>>>1;if(lines[mid].startTime<=time)lo=mid+1;else hi=mid}return lo-1}
function interludeAt(track,time){
  const lines=track?.lines??[];
  if(!lines.length)return 'loading';
  if(time<lines[0].startTime-.1)return 'intro';
  const last=lines.at(-1),end=Math.max(last.endTime,last.words?.at(-1)?.endTime??0);
  return time>end+.35?'outro':'';
}
function format(value){const n=Math.max(0,Math.floor(value));return `${Math.floor(n/60).toString().padStart(2,'0')}:${(n%60).toString().padStart(2,'0')}`}
class Boundary extends React.Component {
  state={error:null};static getDerivedStateFromError(error){return{error}}
  componentDidCatch(error){notify('error',String(error.stack??error))}
  render(){return this.state.error?h('div',{className:'empty'},h('strong',null,'渲染器未能启动')):this.props.children}
}
function App(){
  const [state,setState]=React.useState(snapshot),[index,setIndex]=React.useState(-1),[awake,setAwake]=React.useState(active),[wakeRevision,setWakeRevision]=React.useState(0);
  const [controlsOpen,setControlsOpen]=React.useState(false),[interlude,setInterlude]=React.useState('loading');
  const [size,setSize]=React.useState({width:innerWidth,height:innerHeight});
  const stateRef=React.useRef(state), smooth=React.useRef(new PlaybackClock()), pointer=React.useRef({dragged:false});
  const reportedReady=React.useRef(false);
  React.useEffect(()=>{listener=value=>{
    stateRef.current=value;
    const snapped=smooth.current.accept(value);
    // Native snapshots remain authoritative if Chromium temporarily suspends its visible-page RAF.
    if(snapped||!active||document.hidden){
      const raw=smooth.current.at();
      const time=Math.max(0,raw+value.settings.offsetMs/1000);clock.set(time);setIndex(findLine(value.presentationLines,time));setInterlude(interludeAt(value.track,time));
    }
    setState(old=>old?.revision===value.revision&&old?.playing===value.playing&&old?.settings?.background===value.settings?.background&&old?.settings?.backgroundVersion===value.settings?.backgroundVersion&&old?.settings?.backgroundDataUrl===value.settings?.backgroundDataUrl?old:value);
  };if(snapshot)listener(snapshot);return()=>{listener=()=>{}}},[]);
  React.useEffect(()=>{const power=e=>{setAwake(e.detail);if(e.detail)setWakeRevision(n=>n+1)}, visibility=()=>{if(!document.hidden)setWakeRevision(n=>n+1)}, resize=()=>setSize({width:innerWidth,height:innerHeight});window.addEventListener('folia-power',power);document.addEventListener('visibilitychange',visibility);window.addEventListener('resize',resize);return()=>{window.removeEventListener('folia-power',power);document.removeEventListener('visibilitychange',visibility);window.removeEventListener('resize',resize)}},[]);
  const playing=!!state?.playing;
  React.useEffect(()=>{
    if(!awake)return;
    let raf=0,last=-2,lastPhase=null,lastClock=-1;
    const sync=now=>{
      const s=stateRef.current;if(!s)return;
      const raw=smooth.current.at(now);
      const nextClock=Math.max(0,raw+s.settings.offsetMs/1000);
      if(Math.abs(nextClock-lastClock)>1e-4){lastClock=nextClock;clock.set(nextClock);}
      const next=findLine(s.presentationLines,nextClock);if(next!==last){last=next;setIndex(next)}
      const phase=interludeAt(s.track,nextClock);if(phase!==lastPhase){lastPhase=phase;setInterlude(phase);window.__foliaInterlude=phase}
    };
    sync(performance.now());
    if(!playing)return;
    const tick=now=>{sync(now);raf=requestAnimationFrame(tick)};
    raf=requestAnimationFrame(tick);
    return()=>cancelAnimationFrame(raf);
  },[awake,playing,wakeRevision]);
  React.useEffect(()=>{if(!controlsOpen)return;const timer=setTimeout(()=>setControlsOpen(false),3200);return()=>clearTimeout(timer)},[controlsOpen]);
  React.useEffect(()=>{if(state?.settings.aod||!awake)setControlsOpen(false)},[state?.settings.aod,awake]);
  const style=state?.settings.style??'fume', config=state?.settings??{}, track=state?.track;
  const rawTunings=config.tunings;
  const tunings=React.useMemo(()=>Object.fromEntries(visualizers.map(e=>[e.mode,{...defaults[e.mode],...rawTunings?.[e.mode]}])),[rawTunings]);
  const background=React.useMemo(()=>({mode:config.background??'common',transparent:true,url:{items:config.backgroundVersion?[{id:'custom',url:new URL('./custom-background.html?v='+config.backgroundVersion,location.href).href,note:'自定义图片'}]:[],selectedId:'custom'}}),[config.background,config.backgroundVersion]);
  const renderLines=state?.presentationLines??[];
  const currentLine=renderLines[Math.max(0,index)];

  // The native viewport supplies full-panel coordinates without a transformed iframe.
  const virtualWidth=size.width, scale=1, virtualHeight=size.height;
  React.useEffect(()=>{
    if(!state||!awake||reportedReady.current)return;
    let frames=0,id=0;
    const ready=()=>{
      if(document.querySelector('[data-engine-stage] canvas,[data-engine-stage] .font-serif,[data-engine-stage] .font-sans,[data-live-caption]')||!track?.lines?.length){
        reportedReady.current=true;
        notify('ready',discovered.join(','));
        return;
      }
      if(frames++<600)id=requestAnimationFrame(ready);
      else notify('error','Folia mode did not draw: '+style);
    };
    id=requestAnimationFrame(ready);
    return()=>cancelAnimationFrame(id);
  },[state?.revision,style,awake]);
  const shown=controlsOpen&&!config.aod;
  const control=name=>{if(!pointer.current.dragged)action(name)};
  const fallbackTitle=!track?.liveText&&!track?.lines?.length?(track?.title??'').trim():'';
  const showFullCaption=Boolean(track?.liveText||fallbackTitle);
  const fullCaptionText=track?.liveText?track.lines.map(line=>line.fullText).join('\n'):fallbackTitle;
  return h('main',{className:'viewport','data-style':style,
    onPointerDown:e=>{pointer.current={x:e.clientX,y:e.clientY,at:performance.now(),dragged:false}},
    onPointerMove:e=>{const p=pointer.current;if(Math.hypot(e.clientX-p.x,e.clientY-p.y)>12)p.dragged=true},
    onPointerCancel:()=>{pointer.current.dragged=true},
    onPointerUp:e=>{if(!config.nativeControls&&!config.aod&&!pointer.current.dragged&&performance.now()-pointer.current.at<500&&!e.target.closest('button'))setControlsOpen(v=>!v)},
  },
    state&&h(Backdrop,{config,cover:track?.cover??null,playing,awake}),
    state&&track?h('div',{className:'stage','data-engine-stage':true,'data-track-info':interlude||undefined,'aria-label':interlude?`${track.title} ${track.artist??''}`:undefined,style:{width:virtualWidth,height:virtualHeight,transform:`scale(${scale})`}},
      showFullCaption?h(LiveCaption,{text:fullCaptionText,scale:config.textScale,width:size.width,height:size.height}):
      h(Boundary,{key:style},h(React.Fragment,null,h('div',{className:'renderer-content'},h(React.Suspense,{fallback:null},h(addedStyles.some(e=>e.mode===style)?UpstreamStyle:VisualizerRenderer,{
        mode:style,currentTime:clock,currentLineIndex:index,lines:renderLines,theme,audioPower:zero,audioBands,
        songTitle:track.title,songArtist:track.artist,coverUrl:track.cover,seed:track.id||track.title,showText:true,
        staticMode:config.reducedMotion,backgroundStaticMode:config.reducedMotion,paused:!state.playing||!awake,
        background,visualizerTunings:tunings,
        lyricsFontScale:scaleFor(style,currentLine?.fullText??'',config.textScale),subtitleFontScale:config.textScale,
        subtitleOverlayBackground:false,showSubtitleTranslation:false,
        hideTranslationSubtitle:true,subtitleContentMode:'none',
        showHarmonySubtitle:false,isPlayerChromeHidden:true,isPreviewMode:false,
      })))))):
      h('div',{className:'empty'},h('strong',null,track?.title?'等待这一首的歌词':'让音乐，在背面发生。'),h('span',null,state?.connected?'LyricProvider 已连接':'等待 LyricProvider / Lyricon')),
    h(ControlGlass),
    state?.demo&&h('span',{className:'demo'},'演示歌词'),
    !config.nativeControls&&h('div',{className:'controls'+(shown?'':' aod-hidden'),'aria-hidden':!shown,inert:!shown},
      h('button',{'aria-label':'上一首',onClick:()=>control('previous')},icon('previous')),
      h('button',{className:'play','aria-label':state?.playing?'暂停':'播放',onClick:()=>control(state?.playing?'pause':'play')},icon(state?.playing?'pause':'play')),
      h('button',{'aria-label':'下一首',onClick:()=>control('next')},icon('next'))),
  );
}
// Paint one glyph layer. No duplicate text, gradient mask or changing raster filter.
// sendText has no timestamps. A timed renderer can discard past words or fly them offscreen;
// keep the entire caption readable instead of pretending the provider sent karaoke data.
function LiveCaption({text,scale=1,width,height}){
  const ref=React.useRef(null),box=window.FoliaLayout.inspect().reading;
  React.useLayoutEffect(()=>{
    const node=ref.current;if(!node)return;
    let cancelled=false;
    const fit=()=>{
      if(cancelled)return;
      let low=8,high=Math.min(box.width*.13,box.height*.2)*scale;
      for(let i=0;i<10;i++){
        const middle=(low+high)/2;node.style.fontSize=middle+'px';
        // scrollWidth/Height are rounded CSS pixels; tolerate that rounding at the edge.
        if(node.scrollHeight<=box.height*.9+1&&node.scrollWidth<=node.clientWidth+1)low=middle;else high=middle;
      }
      node.style.fontSize=low+'px';
    };
    fit();document.fonts.ready.then(fit);return()=>{cancelled=true};
  },[text,scale,width,height,box.left,box.top,box.width,box.height]);
  return h('div',{'data-live-caption':true,className:'live-caption',style:{left:box.left,top:box.top,width:box.width,height:box.height}},
    h('div',{ref,className:'font-serif'},text));
}
function MonetWord({text,startTime,endTime,timings,currentTime,status,wordColor,baseColor}){
  const ref=React.useRef(null),chars=React.useMemo(()=>lyricGraphemes(text),[text]);
  React.useLayoutEffect(()=>{
    const parse=color=>{const hex=/^#([0-9a-f]{6})([0-9a-f]{2})?$/i.exec(color??'');if(hex)return [parseInt(hex[1].slice(0,2),16),parseInt(hex[1].slice(2,4),16),parseInt(hex[1].slice(4,6),16),hex[2]?parseInt(hex[2],16)/255:1];const nums=String(color).match(/[\d.]+/g)?.map(Number);return nums?.length>=3?[...nums.slice(0,3),nums[3]??1]:[229,232,240,1]};
    const a=parse(baseColor),b=parse(wordColor),dr=b[0]-a[0],dg=b[1]-a[1],db=b[2]-a[2],da=b[3]-a[3];
    const nodes=[...ref.current.children],steps=new Int16Array(nodes.length).fill(-1);
    const same=timings?.length&&timings.every(t=>t.startTime===timings[0].startTime&&t.endTime===timings[0].endTime);
    const span=endTime-startTime,count=Math.max(1,chars.length);
    const update=time=>{
      for(let i=0;i<nodes.length;i++){
        let p=0;
        if(status==='passed')p=1;
        else if(status==='active'){
          const timing=!same?timings?.[i]:null;
          const start=timing?.startTime??startTime+span*i/count,end=timing?.endTime??startTime+span*(i+1)/count;
          p=Math.max(0,Math.min(1,(time-start)/Math.max(.04,end-start)));
        }
        const q=Math.round(p*255);
        if(steps[i]===q)continue;
        steps[i]=q;
        nodes[i].style.color=`rgba(${Math.round(a[0]+dr*p)},${Math.round(a[1]+dg*p)},${Math.round(a[2]+db*p)},${(a[3]+da*p).toFixed(3)})`;
      }
    };
    update(currentTime.get());
    return status==='active'?currentTime.on('change',update):undefined;
  },[text,startTime,endTime,timings,currentTime,status,wordColor,baseColor,chars.length]);
  return h('span',{ref,'data-monet-original':true,'data-monet-single-layer':true,style:{whiteSpace:'pre-wrap'}},chars.map((char,i)=>h('span',{key:i},char)));
}
window.FoliaMonetWord=props=>h(MonetWord,props);
function ControlGlass(){
  const [glass,setGlass]=React.useState(null);
  React.useEffect(()=>{const update=e=>setGlass(e.detail);window.addEventListener('folia-controls',update);return()=>window.removeEventListener('folia-controls',update)},[]);
  return h('div',{className:'control-glass'+(glass?.visible?' visible':''),'data-control-glass':true,style:glass?{left:glass.left*100+'%',top:glass.top*100+'%',width:glass.width*100+'%',height:glass.height*100+'%'}:{}});
}
function Background(){
  const [state,setState]=React.useState(snapshot),[awake,setAwake]=React.useState(active);
  React.useEffect(()=>{listener=value=>setState(old=>old?.revision===value.revision&&old?.playing===value.playing&&old?.settings?.background===value.settings?.background&&old?.settings?.backgroundVersion===value.settings?.backgroundVersion&&old?.settings?.backgroundDataUrl===value.settings?.backgroundDataUrl?old:value);if(snapshot)listener(snapshot);const power=e=>setAwake(e.detail);window.addEventListener('folia-power',power);return()=>{listener=()=>{};window.removeEventListener('folia-power',power)}},[]);
  React.useEffect(()=>{if(state)notify('ready',discovered.join(','))},[state?.revision]);
  if(!state)return null;
  return h(Backdrop,{config:state.settings,cover:state.track?.cover??null,playing:state.playing,awake});
}
const Backdrop=React.memo(function Backdrop({config,cover,playing,awake}){
  const [liveBgData,setLiveBgData]=React.useState(()=>typeof window.__foliaMusicBgData==='string'?window.__foliaMusicBgData:'');
  React.useEffect(()=>{const onBg=e=>setLiveBgData(typeof e.detail==='string'?e.detail:'');window.addEventListener('folia-music-bg',onBg);return()=>window.removeEventListener('folia-music-bg',onBg)},[]);
  if(config.style==='nebbia'&&config.tunings?.nebbia?.behind!=='backdrop')return null;
  if(config.background==='monet')return h('div',{'data-background-mode':'monet',style:{position:'absolute',inset:0,overflow:'hidden',background:'#0b1020'}},h(CoverBackdrop,{cover,awake,playing,reduced:config.reducedMotion}));
  if(config.background==='url'){
    const directSrc=config.backgroundDataUrl||liveBgData||(config.backgroundVersion&&location.origin!=='null'?location.origin+'/custom-background-image?v='+config.backgroundVersion:'');
    return h('div',{'data-background-mode':'url',style:{position:'absolute',inset:0,overflow:'hidden',background:'#0b1020'}},
      directSrc&&h('img',{key:`bg-${config.backgroundVersion||0}-${directSrc.length}`,src:directSrc,alt:'',style:{position:'absolute',inset:0,width:'100%',height:'100%',objectFit:'cover',filter:'brightness(.55)'}}),
      h('div',{style:{position:'absolute',inset:0,background:'linear-gradient(to bottom, rgba(0,0,0,0.15), rgba(0,0,0,0.35))',pointerEvents:'none'}}));
  }
  return h('div',{'data-background-mode':config.background,style:{position:'absolute',inset:0,overflow:'hidden',backgroundColor:theme.backgroundColor}},
    h(React.Suspense,{fallback:null},backgroundFor(config.background??'common').render({
      config:{mode:config.background,url:{items:config.backgroundVersion?[{id:'custom',url:new URL('./custom-background.html?v='+config.backgroundVersion,location.href).href,note:'自定义图片'}]:[],selectedId:'custom'}},
      theme,isDaylight:false,coverUrl:cover,audioPower:zero,audioBands,seed:'folia-rear-background',
      staticMode:config.reducedMotion,paused:!awake||!playing,
    })));
});
function Parameters(){
  const {t,i18n}=useTranslation();
  React.useEffect(()=>{i18n?.changeLanguage('zh-CN')},[i18n]);
  const [state,setState]=React.useState(snapshot);
  React.useEffect(()=>{listener=value=>setState(value);if(snapshot)setState(snapshot);notify('ready',discovered.join(','));return()=>{listener=()=>{}}},[]);
  if(!state)return null;
  if(addedStyles.some(entry=>entry.mode===state.settings.style))return h(AddedParameters,{mode:state.settings.style,saved:state.settings.tunings?.[state.settings.style]??{},onChange:next=>{
    const tunings={...state.settings.tunings,[state.settings.style]:next};snapshot={...state,settings:{...state.settings,tunings}};setState(snapshot);notify('tuning',JSON.stringify(tunings));
  }});
  const mode=state.settings.style,entry=entryFor(mode),tuning={...defaults[mode],...state.settings.tunings?.[mode]};
  const update=patch=>{const tunings={...state.settings.tunings,[mode]:{...tuning,...patch}};const next={...state,settings:{...state.settings,tunings}};snapshot=next;setState(next);notify('tuning',JSON.stringify(tunings))};
  const name=mode[0].toUpperCase()+mode.slice(1);
  const props={t,isDaylight:false,theme,controlCardBg:'#141c2f',rangeInputClass:'folia-range w-full accent-amber-300',
    [`${mode}Tuning`]:tuning,[`on${name}TuningChange`]:update,
    cappellaCustomEmojiImages:[],cappellaCustomAvatarImages:[],onSliderPointerDown:()=>{},onSliderCommit:()=>{}};
  return h('section',{className:'parameters'},h('h1',null,t(entry.labelKey)),
    h('button',{className:'reset',onClick:()=>update(defaults[mode]??{})},'恢复此样式默认参数'),
    entry.renderSettingsPanel?h(React.Suspense,{fallback:h('span',null,'加载参数…')},entry.renderSettingsPanel(props)):
      h('p',null,'此样式没有独立参数，可以在主界面调整字号、翻译和动态效果。'));
}
const query=new URLSearchParams(location.search);
DOM.createRoot(document.getElementById('root')).render(h(Boundary,null,h(query.has('parameters')?Parameters:query.has('background')?Background:App)));
notify('boot',JSON.stringify(window.FoliaRender.registry()));
