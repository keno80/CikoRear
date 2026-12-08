import {dioramaPlan,dioramaUnitRows,dioramaPlainRaster} from './diorama-layout.js';
import {temperaPlacements} from './readable-layout.js';
import {hanabiEntry,packCadenza,constrainDiorama,inspectEntryLayout} from './entry-layout.js';
import {dt as resolveWeight,it as prepare,nt as layout,ut as resolveStack} from './assets/noLyricLines-BKI3KXEv.js';
import {n as surfaceFor} from './assets/visualizerSurface-C0WEtEsN.js';

// Choose real font sizes from the reading box. Words keep their original aspect ratio.
const cache=new Map();
let canvas;
let current=null;
let lastFit=null;
const stableFits=new Map();
let planKey='';
let layoutConfig=null,layoutWidth=0,layoutHeight=0,layoutTrackId=null;
const profiles={
  classic:'word-flow',cadenza:'composition',partita:'composed-rows',fume:'original-motion',
  claddagh:'orbit',tilt:'tilted-rows',diorama:'original-motion',
  monet:'lyric-rail',pendolo:'clockwork',sonnet:'original-motion',tempera:'painting',
  lumiere:'original-motion',hanabi:'original-motion',still:'reading',nebbia:'original-motion',
};
function lineAt(lines,time){
  let lo=0,hi=lines.length;
  while(lo<hi){const mid=(lo+hi)>>>1;if(lines[mid].startTime<=time)lo=mid+1;else hi=mid}
  return lo>0?lines[lo-1]:null;
}
function activeText(){
  const lines=current?.presentationLines??current?.track?.lines??[],time=(current?.position??0)+(current?.settings?.offsetMs??0)/1000;
  return lineAt(lines,time)?.fullText??'';
}
function activeLine(){
  const lines=current?.presentationLines??current?.track?.lines??[],time=(current?.position??0)+(current?.settings?.offsetMs??0)/1000;
  return lineAt(lines,time);
}
export function updateRearLayout(value=current){
  if(value)current=value;
  if(document.documentElement.dataset.foliaSurface!=='rear-lyrics-panel')return false;
  const width=innerWidth,height=innerHeight,config=current?.settings??{};
  // Keep the position snapshot current for authored motion, but geometry/CSS and tuning
  // serialization only change with settings, song identity or actual viewport size.
  if(config===layoutConfig&&width===layoutWidth&&height===layoutHeight&&current?.track?.id===layoutTrackId)return false;
  layoutConfig=config;layoutWidth=width;layoutHeight=height;layoutTrackId=current?.track?.id;
  const safe=config.readingBox??{left:0,top:0,right:1,bottom:1};
  const controlLeft=Math.max(0,Math.min(width-1,safe.left*width));
  // The focal column is biased right, with a soft overlap into the camera band. Its edges are
  // composition guides; the complete foreground remains paintable on both sides of this column.
  const left=controlLeft*.88;
  const top=Math.max(safe.top*height,Math.min(height*.212,Math.min(width,height)*.212));
  const bottom=Math.min(safe.bottom*height,height-Math.min(width,height)*.154);
  const next={left:left+2,top,width:Math.max(1,safe.right*width-left-4),height:Math.max(1,bottom-top)};
  const previous=window.__foliaRearViewport;
  window.__foliaRearViewport=next;
  window.__foliaTypeUnit=Math.max(.25,Math.min(width,height)/596);
  const unit=window.__foliaTypeUnit;
  document.documentElement.style.setProperty('--folia-unit',`${unit}px`);
  const controlsScale=Math.min(next.width*.9,Math.min(width,height)*.84,next.height*2.2)/500;
  document.documentElement.style.setProperty('--folia-controls-scale',String(controlsScale));
  document.documentElement.style.setProperty('--folia-controls-center',`${next.left+next.width/2}px`);
  const key=[config.style,current?.track?.id,next.left,next.top,next.width,next.height,config.textScale,JSON.stringify(config.tunings??{})].join('|');
  if(key!==planKey){planKey=key;stableFits.clear()}
  document.documentElement.style.setProperty('--folia-read-left',`${controlLeft}px`);
  return !previous||Object.keys(next).some(key=>Math.abs(next[key]-previous[key])>.5);
}
function fontTarget(text,theme,options={}){
  const surface=surfaceFor()??window.__foliaRearViewport;if(!surface)return null;
  canvas??=document.createElement('canvas');
  const context=canvas.getContext('2d');
  context.font=`${resolveWeight(theme,700)} 100px ${resolveStack(theme)}`;
  const units=Math.max(1,context.measureText(text||'音乐').width/100);
  const rows=options.rows??(units<=4?1:units<=12?2:units<=24?3:4);
  const perRow=Math.max(1,Math.ceil(units/rows));
  const reduced=['monet','pendolo'].includes(current?.settings?.style);
  return Math.min(reduced?72*(window.__foliaTypeUnit??1)/(1+Math.max(0,units-5)*.025):surface.height*.56,surface.width*.98/(perRow*1.24),surface.height*.92/(rows*1.36));
}
export function fitRearLyricFont(text,theme,options={}){
  const surface=surfaceFor();
  if(!surface||!text.trim())return null;
  const {scale=1,weight=resolveWeight(theme,700),widthRatio=.98,heightRatio=.98}=options;
  const units=Array.from(text.trim()).length;
  const maxLines=options.maxLines??(units<=4?1:units<=12?2:units<=24?3:4);
  const family=resolveStack(theme),width=Math.max(24,surface.width*widthRatio),height=Math.max(24,surface.height*heightRatio);
  const focus=current?.settings?.style==='still'&&text!==activeText()?'context':'main';
  const key=[text,family,weight,width,height,maxLines,scale,focus].join('|');
  if(cache.has(key)){const hit=cache.get(key);cache.delete(key);cache.set(key,hit);return hit}
  canvas??=document.createElement('canvas');
  const context=canvas.getContext('2d');
  context.font=`${weight} 100px ${family}`;
  // Upstream animated words have margins and breathing motion. Include that space in font fitting
  // instead of enlarging a long sentence and letting a later transform squeeze it back down.
  const planned=fontTarget(text,theme,options.maxLines?{rows:1}:{});
  const ceiling=height/(maxLines*1.28);
  let low=10,high=Math.max(low,Math.min(ceiling,planned)*scale);
  const fitWidth=width/1.12;
  for(let i=0;i<9&&high-low>.4;i++){
    const size=(low+high)/2;
    const measured=layout(prepare(text,`${weight} ${size}px ${family}`),fitWidth,size*1.28);
    if(measured.lines.length<=maxLines&&measured.lines.length*size*1.28<=height)low=size;
    else high=size;
  }
  const result=Math.floor(focus==='context'?Math.min(52,low):low);
  cache.set(key,result);
  if(cache.size>256)cache.delete(cache.keys().next().value);
  return result;
}
export function rearJitterScale(){return surfaceFor()?.22:1}

// Partita composes several rows inside one lyric sentence. Fit its actual widest row so a
// two-character row is not sized using the character count of the entire sentence.
export function rowTextFor(columns,fallback,theme){
  canvas??=document.createElement('canvas');
  const context=canvas.getContext('2d');
  context.font=`${resolveWeight(theme,700)} 100px ${resolveStack(theme)}`;
  let widest='',width=-1;
  for(const column of columns)for(const row of column.words){
    const text=(row.displayWords??row.chunkWords).map(word=>word.text).join('');
    const measured=context.measureText(text).width+Array.from(text).length*22;
    if(measured>width){widest=text;width=measured}
  }
  return widest||fallback;
}

// All spatial renderers share one aspect-preserving focal fit. Decorative layers retain their
// full-panel coordinates, including the camera band. No rectangle is used as a paint mask.
export function fitFocal(bounds,safe){
  if(current?.settings?.style==='claddagh')return {...bounds,scale:1};
  if(['partita','classic','still','cadenza','sonnet'].includes(current?.settings?.style)){
    // The upstream content layer already uses the reading column. Its planned rows stay fixed.
    return {...bounds,scale:1};
  }
  const line=activeLine(),time=current?.position??0;
  const maxWidth=safe.width*.96,maxHeight=safe.height*.92;
  if(['cadenza','tempera'].includes(current?.settings?.style)){
    const scale=Math.min(1,maxWidth/Math.max(1,bounds.width),maxHeight/Math.max(1,bounds.height));
    const width=bounds.width*scale,height=bounds.height*scale;
    return {left:Math.max(safe.left,Math.min(bounds.left+(bounds.width-width)/2,safe.left+safe.width-width)),top:Math.max(safe.top,Math.min(bounds.top+(bounds.height-height)/2,safe.top+safe.height-height)),width,height,scale};
  }
  const key=`${planKey}|${line?.startTime??0}`;
  let fixed=stableFits.get(key);
  if(fixed){stableFits.delete(key);stableFits.set(key,fixed)}
  if(!fixed){
    // Let the original entry motion finish before choosing one fixed pose for this lyric line.
    if(line&&time-line.startTime<.45)return {...bounds,scale:1};
    const scale=Math.min(1,maxWidth/Math.max(1,bounds.width),maxHeight/Math.max(1,bounds.height));
    fixed={scale,dx:safe.left+safe.width/2-(bounds.left+bounds.width/2)*scale,dy:safe.top+safe.height/2-(bounds.top+bounds.height/2)*scale};
    stableFits.set(key,fixed);if(stableFits.size>96)stableFits.delete(stableFits.keys().next().value);
  }
  const {scale,dx,dy}=fixed;
  const fitted={left:bounds.left*scale+dx,top:bounds.top*scale+dy,width:bounds.width*scale,height:bounds.height*scale,scale};
  lastFit={bounds,safe,fitted};return fitted;
}
function inkBounds(line){
  let left=Infinity,top=Infinity,right=-Infinity,bottom=-Infinity;
  for(const item of line.glyphs){
    if(item.blank||!item.glyph.visible||item.glyph.alpha<.07)continue;
    const matrix=item.glyph.getGlobalTransform(),slice=line.layout.glyphs[item.index];
    const halfWidth=(slice?.charWidth??line.layout.fontPx)*.5,halfHeight=line.layout.fontPx*.56;
    const x=Math.abs(matrix.a)*halfWidth+Math.abs(matrix.c)*halfHeight;
    const y=Math.abs(matrix.b)*halfWidth+Math.abs(matrix.d)*halfHeight;
    left=Math.min(left,matrix.tx-x);right=Math.max(right,matrix.tx+x);
    top=Math.min(top,matrix.ty-y);bottom=Math.max(bottom,matrix.ty+y);
  }
  return Number.isFinite(left)?{x:left,y:top,width:right-left,height:bottom-top}:line.holder.getBounds();
}
function focusSegments(segments,time){
  return [segments.find(segment=>segment.role==='hero')??segments.find(segment=>segment.role==='semi-hero')??segments[0]].filter(Boolean);
}
function fumeSentence(block,viewport,columnWidth){
  const rows=block.renderLines;
  const left=Math.min(...rows.map(row=>row.left)),right=Math.max(...rows.map(row=>row.left+row.width));
  const top=Math.min(...rows.map(row=>row.top)),bottom=Math.max(...rows.map(row=>row.top+block.lineHeight));
  const height=window.__foliaRearViewport?.height??viewport.height;
  const short=Array.from(block.line.fullText).length<=4;
  return {x:block.x+(left+right)/2,y:block.y+(top+bottom)/2,
    scale:Math.max(.001,Math.min((columnWidth??viewport.width)*.9/Math.max(1,right-left),height*(short?.48:.84)/Math.max(1,bottom-top),baseFont('fume',block.line.fullText)/Math.max(1,block.fontPx)))};
}
function baseFont(mode,text=activeText()){
  const unit=window.__foliaTypeUnit??1;
  const theme={fontStyle:'serif',fontWeight:500};
  const desired=fontTarget(text,theme)??96;
  const surface=surfaceFor();
  if(!surface)return Math.min(96*unit,desired);
  if(mode==='cadenza')return Math.min(110*unit,desired*.82);
  if(mode==='claddagh')return Math.min(110*unit,desired*.72,surface.height*.29);
  if(mode==='monet')return Math.min(64*unit,desired*.94);
  if(mode==='pendolo')return Math.min(68*unit,desired);
  return desired;
}
export function scaleFor(mode,text,scale){
  if(mode==='sonnet')return scale*1.16; // Module 0.1.8 typography.
  if(mode==='fume')return scale*1.08;
  if(mode==='diorama')return scale*1.12;
  // Tilt's own layout measures its text before painting; size that layout, not its final bitmap.
  if(mode==='tilt')return scale*Math.max(1,Math.min(3.6,(fontTarget(text,{fontStyle:'serif',fontWeight:500})??96)/50));
  return scale;
}
let cadenceTrack=null,cadence=1;
function motionCadence(){
  const track=current?.track;
  if(track!==cadenceTrack){
    cadenceTrack=track;
    const lines=track?.lines??[],gaps=lines.slice(1).map((line,i)=>line.startTime-lines[i].startTime).filter(gap=>gap>.06).sort((a,b)=>a-b);
    const gap=gaps[Math.floor(gaps.length*.25)]??8;
    cadence=gap<.9?Math.max(.055,Math.min(1,gap/2.4)):1;
  }
  return cadence;
}
function pendoloSweep(timings,offsets,row,time,end){
  const full=Math.max(row.width,offsets.at(-1)??0);
  const last=timings.at(-1);
  if(time>=end-.035||last&&time>=last.endTime-.025)return full+40;
  if(!timings.length)return 0;
  if(timings.every(t=>t.startTime===timings[0].startTime&&t.endTime===timings[0].endTime)){
    const first=timings[0],progress=Math.max(0,Math.min(1,(time-first.startTime)/Math.max(.001,first.endTime-first.startTime)));
    const count=Math.max(row.graphemeEnd,Array.from(activeText()).length),local=Math.max(0,Math.min(timings.length,progress*count-row.graphemeStart));
    const index=Math.floor(local),a=offsets[index]??full,b=offsets[index+1]??full;
    return a+(b-a)*(local-index);
  }
  for(let i=0;i<timings.length;i++){
    const t=timings[i],a=offsets[i]??0,b=offsets[i+1]??a;
    if(time<t.startTime)return a;
    if(time<=t.endTime)return a+(b-a)*(time-t.startTime)/Math.max(.001,t.endTime-t.startTime);
  }
  return full+40;
}
function focusShift(mode){
  const box=window.__foliaRearViewport;
  return {x:mode==='fume'&&activeLine()?.sentenceTimed&&box?box.left+box.width/2-innerWidth/2:(box?.left??0)*(mode==='fume'?.82:.64),y:box?box.top+box.height/2-innerHeight/2:0};
}
function dioramaCamera(camera){
  if(!camera?.setViewOffset)return;
  const shift=focusShift('diorama'),key=[innerWidth,innerHeight,shift.x,shift.y].join('|');
  camera.userData.foliaBias=key;
  camera.zoom=1;
  camera.setViewOffset(innerWidth,innerHeight,-shift.x,-shift.y,innerWidth,innerHeight);
}
function lumiereHero(original){const b=window.__foliaRearViewport,scale=current?.settings?.textScale??1;const actual=Math.min(original*1.28*scale,b.height*.34,Math.min(innerWidth,innerHeight)*.22);window.__foliaLumiereType={original,actual,factor:1.28};return actual;}
window.FoliaLayout={dioramaPlan,dioramaUnitRows,dioramaPlainRaster,lumiereHero,dioramaColumns:()=>Math.max(4,Math.min(12,Math.floor((window.__foliaRearViewport?.width??innerWidth)*.88/(68*(window.__foliaTypeUnit??1)*1.12*Math.max(.5,current?.settings?.textScale??1))))),dioramaScale:(distance,fov)=>2*distance*Math.tan(fov*Math.PI/360)*68*(window.__foliaTypeUnit??1)/innerHeight/.62,temperaPlacements,hanabiEntry,packCadenza,constrainDiorama:(camera,group,ink)=>constrainDiorama(camera,group,ink,window.__foliaRearViewport),focusShift,dioramaCamera,desktopMotion:()=>['fume','diorama'].includes(current?.settings?.style),fit:fitFocal,font:baseFont,inkBounds,focusSegments,fumeSentence,pendoloSweep,motionCadence,originalMode:()=>profiles[current?.settings?.style]==='original-motion',inspect:()=>({mode:current?.settings?.style,strategy:profiles[current?.settings?.style],reading:window.__foliaRearViewport,text:activeText(),font:baseFont(current?.settings?.style),paint:{width:innerWidth,height:innerHeight},mask:false,lastFit,entry:inspectEntryLayout()})};
updateRearLayout();window.addEventListener('resize',()=>updateRearLayout());
