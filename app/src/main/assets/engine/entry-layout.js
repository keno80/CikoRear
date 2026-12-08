import {packCadenza,inspectCadenza} from './cadenza-layout.js';
export {packCadenza};
const entries=new WeakMap();
let lastDiorama=null;

let lastHanabi=[];
function transformedRect(rect,m){
  let left=Infinity,top=Infinity,right=-Infinity,bottom=-Infinity;
  for(const x of [rect.x,rect.x+rect.width])for(const y of [rect.y,rect.y+rect.height]){
    const px=m.a*x+m.c*y+m.tx,py=m.b*x+m.d*y+m.ty;
    left=Math.min(left,px);right=Math.max(right,px);top=Math.min(top,py);bottom=Math.max(bottom,py);
  }
  return {x:left,y:top,width:right-left,height:bottom-top};
}
function softLimit(value,low,high,knee){
  if(low>=high)return (low+high)/2;
  knee=Math.max(.01,Math.min(knee,(high-low)/4));
  if(value<low-knee)return low;
  if(value<low+knee)return low+(value-low+knee)**2/(4*knee);
  if(value>high+knee)return high;
  if(value>high-knee)return high-(high-value+knee)**2/(4*knee);
  return value;
}
// The entry uses the complete layout, even before its glyphs become visible. A fixed screen-space
// correction does not rotate with the world. Only the physical panel limits the later flight.
export function hanabiEntry(shots,time,safe){
  if(!safe)return null;
  const physicalLeft=parseFloat(getComputedStyle(document.documentElement).getPropertyValue('--folia-read-left'))||safe.left;
  safe={...safe,width:safe.width-(Math.max(safe.left,physicalLeft)-safe.left),left:Math.max(safe.left,physicalLeft)};
  const unit=window.__foliaTypeUnit??1,pad=10*unit,frames=[];
  let result=null;
  for(const item of shots){
    const node=item.container;let entry=entries.get(node);
    if(entry){node.setFromMatrix(entry.original);if(time<entry.time-.3){entries.delete(node);entry=null;}}
    if(!item.text||!item.shot.line||item.shot.textHidden||time<Math.max(item.lifeStart,item.shot.line.startTime-.25)||time>item.lifeEnd)continue;
    const local=item.text.bounds;
    if(!local||local.width<1||local.height<1)continue;
    node.updateLocalTransform();
    const world=node.getGlobalTransform(),textWorld=item.text.view.getGlobalTransform();
    const bounds=transformedRect(local,textWorld),cx=bounds.x+bounds.width/2,cy=bounds.y+bounds.height/2;
    const radius=Math.hypot(bounds.width,bounds.height)/2+Math.min(bounds.width,bounds.height)*.12;
    if(!entry){
      const scale=Math.min(1,(safe.width-2*pad)/(bounds.width*1.12),(safe.height-2*pad)/(bounds.height*1.12),(Math.min(innerWidth,innerHeight)-2*pad)/(2*radius*1.2));
      const halfW=bounds.width*scale*.56,halfH=bounds.height*scale*.56;
      const targetX=Math.max(safe.left+pad+halfW,Math.min(safe.left+safe.width-pad-halfW,cx));
      const targetY=Math.max(safe.top+pad+halfH,Math.min(safe.top+safe.height-pad-halfH,cy));
      entry={original:node.localTransform.clone(),scale,dx:targetX-cx,dy:targetY-cy,time};entries.set(node,entry);
    }
    entry.time=time;
    const r=radius*entry.scale,knee=12*unit;
    const x=softLimit(cx+entry.dx,pad+r,innerWidth-pad-r,knee);
    const y=softLimit(cy+entry.dy,pad+r,innerHeight-pad-r,knee);
    // Exit animation can leave the panel normally; it never gets pulled back into the camera column.
    const phase=Math.max(0,Math.min(1,(time-item.shot.line.endTime)/.4)),weight=1-phase*phase*(3-2*phase);
    const scale=1+(entry.scale-1)*weight,dx=(x-cx*entry.scale)*weight,dy=(y-cy*entry.scale)*weight;
    const desired=world.clone();desired.a*=scale;desired.b*=scale;desired.c*=scale;desired.d*=scale;desired.tx=world.tx*scale+dx;desired.ty=world.ty*scale+dy;
    node.setFromMatrix(node.parent.getGlobalTransform().invert().append(desired));
    const corrected=transformedRect(local,item.text.view.getGlobalTransform());
    result={left:corrected.x,top:corrected.y,width:corrected.width,height:corrected.height};
    frames.push({...result,time,start:item.shot.line.startTime,end:item.shot.line.endTime,scale:entry.scale});
  }
  lastHanabi=frames;return result;
}

// Bound the camera projection, not individual planes. The corridor and sung glyphs move together.
export function constrainDiorama(camera,group,ink,safe){
  if(!camera?.setViewOffset||!group||!ink||!safe)return;
  camera.updateMatrixWorld();group.updateWorldMatrix(true,true);
  const project=()=>{
    let left=Infinity,top=Infinity,right=-Infinity,bottom=-Infinity;
    for(let corner=0;corner<4;corner++){
      const p=ink.min.clone().set(corner&1?ink.max.x:ink.min.x,corner&2?ink.max.y:ink.min.y,0).applyMatrix4(group.matrixWorld).project(camera);
      if(!Number.isFinite(p.x+p.y)||p.z>1)return null;
      const x=(p.x+1)*innerWidth/2,y=(1-p.y)*innerHeight/2;
      left=Math.min(left,x);right=Math.max(right,x);top=Math.min(top,y);bottom=Math.max(bottom,y);
    }
    return {left,top,right,bottom};
  };
  let bounds=project();if(!bounds)return;
  const zoom=Math.min(1,(safe.width-20)/Math.max(1,bounds.right-bounds.left),(safe.height-20)/Math.max(1,bounds.bottom-bounds.top));
  if(zoom<1){camera.zoom=Math.max(.001,zoom);camera.updateProjectionMatrix();bounds=project();if(!bounds)return;}
  const {left,top,right,bottom}=bounds;
  const dx=left<safe.left+8?safe.left+8-left:right>safe.left+safe.width-8?safe.left+safe.width-8-right:0;
  const dy=top<safe.top+8?safe.top+8-top:bottom>safe.top+safe.height-8?safe.top+safe.height-8-bottom:0;
  if(dx||dy){const v=camera.view;camera.setViewOffset(innerWidth,innerHeight,v.offsetX-dx,v.offsetY-dy,innerWidth,innerHeight);}
  lastDiorama={left:left+dx,top:top+dy,right:right+dx,bottom:bottom+dy};
}
export function inspectEntryLayout(){return {packing:inspectCadenza(),diorama:lastDiorama,hanabi:lastHanabi};}
