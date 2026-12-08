// Native snapshots correct the anchor; only the animation loop writes the visible clock.
export class PlaybackClock {
  value=0;anchor=null;lastNow=0;key='';revision=undefined;
  accept(snapshot,now=performance.now(),wall=Date.now()){
    const track=snapshot.track,key=track.id||`${track.title}|${track.artist}`;
    const speed=Number.isFinite(snapshot.speed)?snapshot.speed:1;
    const position=Math.max(0,(snapshot.position||0)+(snapshot.playing?Math.max(0,wall-(snapshot.sentAt||wall))/1000*speed:0));
    const predicted=this.anchor?this.anchor.position+(this.anchor.playing?Math.max(0,now-this.anchor.at)/1000*this.anchor.speed:0):position;
    const snapped=!this.anchor||key!==this.key||snapshot.clockRevision!==this.revision||!snapshot.playing||Math.abs(position-predicted)>.75;
    if(snapped){this.value=position;this.lastNow=now}
    this.key=key;this.revision=snapshot.clockRevision;this.anchor={position,at:now,playing:snapshot.playing,speed};
    return snapped;
  }
  at(now=performance.now()){
    const anchor=this.anchor;if(!anchor)return this.value;
    const elapsed=Math.max(0,now-this.lastNow)/1000;
    const target=anchor.position+(anchor.playing?Math.max(0,now-anchor.at)/1000*anchor.speed:0);
    if(!anchor.playing)this.value=anchor.position;
    else {this.value+=elapsed*anchor.speed;this.value+=(target-this.value)*Math.min(1,elapsed*1.5)}
    // Song.duration is descriptive/optional. It must never truncate the authoritative
    // progress stream (including captions and providers still extending a Song).
    this.lastNow=now;this.value=Math.max(0,this.value);return this.value;
  }
}
