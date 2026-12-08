// A persistent opaque surface. Decode and blur offscreen, then publish one complete frame.
export function makeCoverBackdrop(React){
  return function CoverBackdrop({cover,awake,playing,reduced}){
    const ref=React.useRef(null),state=React.useRef({current:null,previous:null,swapAt:0,elapsed:0,last:0,requestDraw:null});
    React.useEffect(()=>{
      if(!cover){
        const live=state.current;live.current=null;live.previous=null;live.swapAt=0;
        live.requestDraw?.();return;
      }
      let cancelled=false;
      const image=new Image();image.src=cover;
      image.decode().then(()=>{
        if(cancelled)return;
        const bitmap=document.createElement('canvas');bitmap.width=480;bitmap.height=300;
        const ctx=bitmap.getContext('2d',{alpha:false});ctx.fillStyle='#0b1020';ctx.fillRect(0,0,480,300);
        const ratio=Math.max(528/image.width,348/image.height),w=image.width*ratio,h=image.height*ratio;
        ctx.filter='blur(14px)';ctx.drawImage(image,(480-w)/2,(300-h)/2,w,h);ctx.filter='none';
        const live=state.current;live.previous=live.current;live.current=bitmap;live.swapAt=performance.now();
        window.__foliaBackgroundDecodes=(window.__foliaBackgroundDecodes??0)+1;
        live.requestDraw?.();
      }).catch(()=>{});
      return()=>{cancelled=true};
    },[cover]);
    React.useEffect(()=>{
      const canvas=ref.current,ctx=canvas.getContext('2d',{alpha:false});
      let id=0,timer=0,lastPaint=0,shade=null;
      const interval=()=>1000/Math.min(window.foliaFrameRate||30,state.current.previous?30:window.__foliaInAod?8:15);
      const requestFrame=()=>{timer=0;id=requestAnimationFrame(draw)};
      const schedule=()=>{
        if(!awake||id||timer)return;
        const delay=lastPaint?lastPaint+interval()-performance.now():0;
        if(delay>4)timer=setTimeout(requestFrame,delay-2);
        else requestFrame();
      };
      const requestDraw=()=>{
        clearTimeout(timer);timer=0;
        schedule();
      };
      const draw=now=>{
        id=0;
        const live=state.current;
        if(lastPaint&&now-lastPaint<interval()-1){schedule();return;}
        lastPaint=now;
        const viewW=innerWidth,viewH=innerHeight;
        const w=Math.max(1,Math.round(viewW*.5)),h=Math.max(1,Math.round(viewH*.5));
        if(canvas.width!==w||canvas.height!==h){canvas.width=w;canvas.height=h;shade=null;}
        if(live.last&&awake&&playing&&!reduced)live.elapsed+=Math.min(.1,(now-live.last)/1000);
        live.last=now;
        const x=Math.sin(live.elapsed*.09)*w*.018,y=Math.cos(live.elapsed*.073)*h*.018;
        const fade=Math.min(1,Math.max(0,(now-live.swapAt)/850));
        ctx.globalAlpha=1;ctx.fillStyle='#0b1020';ctx.fillRect(0,0,w,h);
        const paint=(image,alpha)=>{if(!image||alpha<=0)return;ctx.globalAlpha=alpha;ctx.drawImage(image,-w*.055+x,-h*.055+y,w*1.11,h*1.11);};
        paint(live.previous,1);paint(live.current,live.previous?fade:1);
        if(fade===1)live.previous=null;
        ctx.globalAlpha=1;
        if(!shade){shade=ctx.createLinearGradient(0,0,w,0);shade.addColorStop(0,'#0b10202e');shade.addColorStop(.34,'#0b102052');shade.addColorStop(.7,'#0b1020a8');shade.addColorStop(1,'#0b1020d1');}ctx.fillStyle=shade;ctx.fillRect(0,0,w,h);
        window.__foliaBackgroundFrame={width:viewW,height:viewH,ready:!!live.current,fade};
        if(live.previous||(live.current&&playing&&!reduced))schedule();
      };
      state.current.requestDraw=requestDraw;
      window.addEventListener('resize',schedule);
      if(awake)draw(performance.now());
      return()=>{
        clearTimeout(timer);cancelAnimationFrame(id);window.removeEventListener('resize',schedule);
        state.current.requestDraw=null;state.current.last=0;
      };
    },[awake,playing,reduced]);
    return React.createElement('canvas',{ref,'data-cover-backdrop':true,style:{position:'absolute',inset:0,width:'100%',height:'100%'}});
  };
}
