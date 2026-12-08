import {lyricGraphemes} from './lyric-graphemes.js';
const plans=new Map();
let canvas;
function context(){canvas??=document.createElement('canvas');return canvas.getContext('2d');}
export function dioramaPlan(text,font,maxWidth=128*window.FoliaLayout.dioramaColumns()){
  const key=JSON.stringify([text,font,Math.round(maxWidth)]);
  if(plans.has(key))return plans.get(key);
  const ctx=context();ctx.font=font;
  const glyphs=new Map();let offset=0;
  for(const glyph of lyricGraphemes(text)){glyphs.set(offset,glyph);offset+=glyph.length}
  const measure=text=>ctx.measureText(text).width,full=measure(text),count=Math.max(1,Math.ceil(full/maxWidth));
  const build=limit=>{
    const rows=[];let start=0,index=0,lastSpace=-1;
    const push=end=>{const value=text.slice(start,end).trimEnd();rows.push({start,end,text:value,width:measure(value)});start=end;index=end;lastSpace=-1;};
    while(index<text.length){const char=glyphs.get(index),end=index+char.length;
      if(index>start&&measure(text.slice(start,end))>limit){push(lastSpace>start?lastSpace:index);continue;}
      if(/\s/u.test(char))lastSpace=end;index=end;
    }
    if(start<text.length)push(text.length);
    return rows.length?rows:[{start:0,end:0,text:'',width:0}];
  };
  const natural=build(maxWidth),balanced=build(Math.min(maxWidth,Math.max(128,full/count*1.08)));
  const rows=balanced.length>natural.length?natural:balanced;
  const plan={key,rows,width:Math.max(1,...rows.map(r=>r.width)),font,maxWidth};
  plans.set(key,plan);if(plans.size>256)plans.delete(plans.keys().next().value);
  window.__foliaDioramaPlans=[...plans.values()].map(p=>({key:p.key,text:JSON.parse(p.key)[0],rows:p.rows.map(r=>r.text)}));
  return plan;
}
export function dioramaUnitRows(text,units,font,maxWidth){
  const plan=dioramaPlan(text,font,maxWidth),ctx=context();ctx.font=font;
  const positions=units.map(unit=>{
    let index=plan.rows.findIndex(row=>unit.charStart>=row.start&&unit.charStart<row.end);if(index<0)index=plan.rows.length-1;
    const row=plan.rows[index];return {prefixPx:ctx.measureText(text.slice(row.start,unit.charStart)).width,widthPx:row.width,centerY:((plan.rows.length-1)/2-index)*.62*1.4};
  });
  return {rows:plan.rows.map((row,i)=>({...row,first:units.findIndex(u=>u.charStart>=row.start),last:units.findLastIndex(u=>u.charStart<row.end)})),positions};
}
export function dioramaPlainRaster(text,font,makeTexture){
  const plan=dioramaPlan(text,font),em=128,pad=Math.ceil(em*.2),pitch=em*1.4;
  const surface=document.createElement('canvas');surface.width=Math.ceil(plan.width)+2*pad;surface.height=Math.ceil(pitch*plan.rows.length)+2*pad;
  const ctx=surface.getContext('2d');ctx.font=font;ctx.fillStyle='#ffffff';ctx.textAlign='left';ctx.textBaseline='middle';
  plan.rows.forEach((row,i)=>ctx.fillText(row.text,pad+(plan.width-row.width)/2,surface.height/2+(i-(plan.rows.length-1)/2)*pitch));
  return {texture:makeTexture(surface),canvasWidthPx:surface.width,canvasHeightPx:surface.height,advancePx:plan.width,fontPx:em,rows:plan.rows.length,layoutKey:plan.key};
}
