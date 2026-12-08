let last=null;
function seedOf(text){let seed=2166136261;for(const char of text){seed^=char.codePointAt(0);seed=Math.imul(seed,16777619);}return seed>>>0;}
function randomFor(seed){return ()=>{seed=(Math.imul(seed,1664525)+1013904223)>>>0;return seed/4294967296;};}
function overlap(a,b){return Math.max(0,Math.min(a.x+a.w/2,b.x+b.w/2)-Math.max(a.x-a.w/2,b.x-b.w/2))*Math.max(0,Math.min(a.y+a.h/2,b.y+b.h/2)-Math.max(a.y-a.h/2,b.y-b.h/2));}

// A complete sentence is scattered once. Collision envelopes reserve the sung pulse,
// rotation, float and passed drift; revealing another word never changes the composition.
export function packCadenza(placements,width,height){
  if(!placements.length)return placements;
  const viewport=window.__foliaRearViewport,renderWidth=width,renderHeight=height,unit=window.__foliaTypeUnit??1;
  const centerX=viewport&&width>viewport.width+1?viewport.left+viewport.width/2:width/2;
  const centerY=viewport&&height>viewport.height+1?viewport.top+viewport.height/2:height/2;
  width=Math.min(width,viewport?.width??width);height=Math.min(height,viewport?.height??height);
  const margin=Math.min(width,height)*.035,availableW=width-2*margin,availableH=height-2*margin;
  const items=placements.map(p=>{
    const random=randomFor(seedOf(`${p.word.startTime}|${p.wordIndex}|${p.fragmentStartInWord}|${p.text}`));
    const h=p.height/Math.max(.1,p.scale),scale=(p.emphasis>1?1.12:.92)+random()*.13,angle=(random()-.5)*24;
    p.height=h;
    const a=(Math.abs(angle)+5)*Math.PI/180,envelope=scale*1.3*1.04*1.06;
    const w=(p.width*Math.cos(a)+h*Math.sin(a))*envelope+18*unit;
    const hh=(h*Math.cos(a)+p.width*Math.sin(a))*envelope+18*unit;
    return {p,h,scale,angle,w,hEnvelope:hh,seed:seedOf(`${p.text}|${p.wordIndex}|${p.word.startTime}`)};
  });
  const area=items.reduce((sum,item)=>sum+item.w*item.hEnvelope,0);
  let gain=Math.min(1.45,Math.sqrt(availableW*availableH*.65/Math.max(1,area)),availableW/Math.max(...items.map(i=>i.w)),availableH/Math.max(...items.map(i=>i.hEnvelope)));
  let packed=[];
  for(let attempt=0;attempt<18;attempt++){
    packed=[];let failed=false;
    for(const item of [...items].sort((a,b)=>b.w*b.hEnvelope-a.w*a.hEnvelope)){
      const random=randomFor(item.seed),w=item.w*gain,h=item.hEnvelope*gain;
      const preferred={x:(random()-.5)*(availableW-w),y:(random()-.5)*(availableH-h)};
      let best=null;
      for(let k=0;k<260;k++){
        const candidate={x:k===0?preferred.x:(random()-.5)*(availableW-w),y:k===0?preferred.y:(random()-.5)*(availableH-h),w,h,item};
        const collision=packed.reduce((sum,other)=>sum+overlap(candidate,other),0);
        const distance=((candidate.x-preferred.x)/width)**2+((candidate.y-preferred.y)/height)**2;
        const score=collision*1000+distance;
        if(!best||score<best.score)best={...candidate,score,collision};
      }
      if(best.collision>.01){failed=true;break;}
      packed.push(best);
    }
    if(!failed)break;
    gain*=.94;
  }
  // Extremely dense text still gets a complete result; make another conservative pass if needed.
  if(packed.length!==items.length){
    const columns=Math.ceil(Math.sqrt(items.length*availableW/availableH)),rows=Math.ceil(items.length/columns);
    gain=Math.min(gain,availableW/columns/Math.max(...items.map(i=>i.w)),availableH/rows/Math.max(...items.map(i=>i.hEnvelope)));
    packed=items.map((item,i)=>({item,x:(i%columns+.5)*availableW/columns-availableW/2,y:(Math.floor(i/columns)+.5)*availableH/rows-availableH/2,w:item.w*gain,h:item.hEnvelope*gain}));
  }
  for(const box of packed){
    const {p,scale,angle,seed}=box.item,random=randomFor(seed+31);
    p.x=box.x+centerX-renderWidth/2-p.width/2;
    p.y=box.y+centerY-renderHeight*.42+p.height*.42;
    p.scale=scale*gain;p.rotate=angle;p.passedRotate=(random()-.5)*6;
    p.passedDriftX=(random()-.5)*6*unit;p.passedDriftY=(random()-.5)*6*unit;
    p.entryOffsetX=(random()-.5)*10*unit;p.entryOffsetY=(random()-.5)*10*unit;
  }
  const left=Math.min(...packed.map(b=>b.x-b.w/2)),right=Math.max(...packed.map(b=>b.x+b.w/2)),top=Math.min(...packed.map(b=>b.y-b.h/2)),bottom=Math.max(...packed.map(b=>b.y+b.h/2));
  last={width:right-left,height:bottom-top,availableWidth:width,availableHeight:height,scattered:true,boxes:packed.map(b=>({x:b.x+centerX,y:b.y+centerY,width:b.w,height:b.h,angle:b.item.angle,text:b.item.p.text})),overlapPairs:packed.flatMap((a,i)=>packed.slice(i+1).filter(b=>overlap(a,b)>.1).map(()=>i)).length};
  return placements;
}
export function inspectCadenza(){return last;}
