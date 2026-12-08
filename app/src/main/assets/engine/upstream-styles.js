import {Bo as requireReact} from './assets/lucide-icons-BUtjWtyt.js';

// Host the original new renderers with the same React, media clock and physical canvas as the
// existing engine. Import their GPU code only when selected; never re-create it on a lyric tick.
const React=requireReact(),h=React.createElement;
const loaders={nebbia:()=>import('./new-styles/nebbia.js')};
export const addedStyles=[{mode:'nebbia',labelKey:'ui.visualizerNebbia',labelFallback:'雾笺'}];
export function UpstreamStyle(props){
  const {mode,currentTime,lines,seed,theme,songTitle,songArtist,paused,staticMode,lyricsFontScale,audioPower,audioBands,visualizerTunings}=props;
  const host=React.useRef(null),runtime=React.useRef(null),latest=React.useRef(props);
  const rearTheme=React.useMemo(()=>({...theme,fontFamily:'Folia Noto Serif SC'}),[theme]);
  latest.current=props;
  const [module,setModule]=React.useState(null),[failed,setFailed]=React.useState(false),[epoch,setEpoch]=React.useState(0);
  const tuning=React.useMemo(()=>module?.normalize(visualizerTunings?.[mode]),[module,visualizerTunings,mode]);
  const song=React.useMemo(()=>({lines,seed,title:songTitle??'',artist:songArtist??'',album:'',isInstrumental:false}),[lines,seed,songTitle,songArtist]);
  const safe=window.__foliaRearViewport,geometry=safe?JSON.stringify(safe):'';
  const scene=tuning?.behind==='aquarium'?'aquarium':'night',seeThrough=tuning?.behind==='backdrop';
  React.useEffect(()=>{let cancelled=false;loaders[mode]().then(value=>{if(!cancelled)setModule(value)}).catch(error=>{if(!cancelled){console.warn('[Folia] style import failed',error);setFailed(true)}});return()=>{cancelled=true}},[mode]);
  React.useEffect(()=>{
    if(!module||!host.current)return;
    const abort=new AbortController();let created=null;
    setFailed(false);
    const ready=()=>{if(!abort.signal.aborted)host.current?.setAttribute('data-upstream-ready','true')};
    const fail=error=>{if(!abort.signal.aborted){console.warn('[Folia] style runtime failed',error);setFailed(true)}};
    (async()=>{
      const p=latest.current,t=module.normalize(p.visualizerTunings?.[mode]);
      // Pin full physical resolution; the scene can reduce costly shadows/reflections itself.
      if(mode==='nebbia')created=new module.NebbiaRuntime({host:host.current,scene,seeThrough,glass:t.glass,
        currentTime,vocal:audioBands.vocal,onFirstFrame:ready,onFailed:()=>fail('WebGL context unavailable'),
        onRestored:()=>{if(!abort.signal.aborted)setEpoch(n=>n+1)}},rearTheme,t,t.render.scale==='global'?1:t.render.scale);

      if(abort.signal.aborted){created.destroy();return}
      runtime.current=created;
      const now=latest.current;
      const nextSong={lines:now.lines,seed:now.seed,title:now.songTitle??'',artist:now.songArtist??'',album:'',isInstrumental:false};
      if(mode==='nebbia'){
        created.setFontScale(now.lyricsFontScale);created.setPlayback(now.paused,now.staticMode);created.setSong(nextSong);
      }
    })().catch(fail);
    return()=>{abort.abort();if(runtime.current===created)runtime.current=null;created?.destroy();host.current?.removeAttribute('data-upstream-ready')};
  },[module,mode,currentTime,epoch,scene,seeThrough,tuning?.glass,geometry]);
  React.useEffect(()=>{const r=runtime.current;if(!r)return;r.setSong(song)},[song,mode]);
  React.useEffect(()=>{const r=runtime.current;if(r&&tuning){r.setTuning(tuning);if(mode==='nebbia')r.setRenderScale(tuning.render.scale==='global'?1:tuning.render.scale)}},[tuning,mode]);
  React.useEffect(()=>{const r=runtime.current;if(!r)return;r.setFontScale(lyricsFontScale);r.setPlayback(paused,staticMode)},[lyricsFontScale,paused,staticMode,mode]);
  React.useEffect(()=>currentTime.on('change',()=>{const r=runtime.current;if(r&&paused){r.requestFrame()}}),[currentTime,paused,mode]);
  const line=lines[Math.max(0,props.currentLineIndex)];
  return h('div',{className:'upstream-style','data-upstream-style':mode},
    h('div',{ref:host,className:'upstream-host','aria-hidden':true}),
    failed&&h('div',{className:'upstream-fallback',style:{left:safe?.left,top:safe?.top,width:safe?.width,height:safe?.height,fontSize:`${Math.min((safe?.height??innerHeight)*.19,72*(window.__foliaTypeUnit??1))*lyricsFontScale}px`}},line?.fullText??songTitle));
}

let schemaPromise;
export function AddedParameters({mode,saved,onChange}){
  const [schema,setSchema]=React.useState(null);
  React.useEffect(()=>{let cancelled=false;schemaPromise??=fetch('./new-styles/schema.json').then(r=>{if(!r.ok)throw Error('Missing style parameters');return r.json()});schemaPromise.then(value=>{if(!cancelled)setSchema(value[mode])});return()=>{cancelled=true}},[mode]);
  if(!schema)return h('section',{className:'parameters'},'加载参数…');
  const read=key=>key.split('.').reduce((value,part)=>value?.[part],saved);
  const put=(key,value)=>{const next=structuredClone({...schema.defaults,...saved});const parts=key.split('.');let target=next;for(const part of parts.slice(0,-1))target=target[part]??={};target[parts.at(-1)]=value;onChange(next)};
  return h('section',{className:'parameters'},h('h1',null,schema.title),
    h('button',{className:'reset',onClick:()=>onChange(schema.defaults)},'恢复此样式默认参数'),
    ...schema.controls.map(control=>{
      const value=read(control.key)??control.default;
      const input=control.type==='boolean'?h('input',{type:'checkbox',checked:value,onChange:e=>put(control.key,e.target.checked)}):
        control.type==='number'?h('input',{type:'range',min:control.min,max:control.max,step:control.step,value,onChange:e=>put(control.key,Number(e.target.value))}):
        h('div',{className:'new-parameter-choices'},...control.options.map(option=>{
          const multiple=control.type==='multiChoice',singleArray=control.type==='singleChoice';
          const single=singleArray?((Array.isArray(value)?value:[value]).find(v=>control.options.some(o=>o.value===v))??control.default[0]):null;
          const selected=multiple?value.includes(option.value):singleArray?single===option.value:value===option.value;
          return h('button',{key:String(option.value),'aria-pressed':selected,onClick:()=>{
            const next=multiple?(selected?value.filter(v=>v!==option.value):[...value,option.value]):singleArray?[option.value]:option.value;
            if(!multiple||next.length>=control.minimum)put(control.key,next);
          }},option.label);
        }));
      return h('label',{className:'new-parameter',key:control.key},h('span',null,control.label),input);
    }));
}
