// Keep Folia's shot grammar, focus interpolation and entrance curves. Readability is planned
// before text measurement; the final pose only biases the original camera into the reading box.
let active=null;
function font(raw,shot,scale=1.16){
  const box=window.__foliaRearViewport;if(!box)return raw;
  const user=scale/1.16;
  // The original builder already measures and packs every word. Its font must not be
  // capped a second time: that made the original close-up compositions look distant.
  const floor=Math.min(box.width*.075,box.height*.13)*user;
  return Math.max(floor,raw);
}
function observe(view){if(active?.deref()!==view)active=new WeakRef(view)}
function pose(view,width,height){
  const box=window.__foliaRearViewport;if(!box)return;
  const cx=box.left+box.width/2,cy=box.top+box.height/2;
  view.container.x=view.baseX+(cx-width/2)+(view.container.x-view.baseX)*box.width/width;
  view.container.y=view.baseY+(cy-height*.48)+(view.container.y-view.baseY)*box.height/height;
  // Ribbon shots deliberately track a long strip word by word. Fitting that entire strip
  // back into one panel defeats the camera and makes its smallest support words unreadable.
  // A constant per-shot lens keeps the original focus interpolation, without live refits.
  const lens=1.35;
  view.container.scale.x*=lens;view.container.scale.y*=lens;
  observe(view);
}
function inspect(){
  const view=active?.deref();if(!view||view.container.destroyed)return null;
  function textNode(node){if(node?.style?.fontSize)return node;for(const child of node?.children??[]){const found=textNode(child);if(found)return found}return null}
  return {kind:view.shot.kind,start:view.shot.startTime,end:view.shot.endTime,pivot:{x:view.container.pivot.x,y:view.container.pivot.y},
    camera:{x:view.container.x,y:view.container.y,scale:view.container.scale.x,rotation:view.container.rotation},
    segments:view.segments.filter(s=>s.role!=='decoration').map(s=>({text:s.displayText,role:s.role,glyphs:s.glyphs.filter(g=>g.isTextGlyph!==false&&!g.isBackgroundShape).map(g=>{
      const text=textNode(g.ink??g.display),m=(text??g.display).getGlobalTransform();
      return {text:text?.text??'',font:(Number(text?.style?.fontSize)||0)*Math.hypot(m.a,m.b),alpha:g.display.alpha,start:g.startTime,bounds:(text??g.display).getBounds()};
    })}))};
}
window.FoliaSonnet={font,pose,observe,inspect};
