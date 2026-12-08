import {lyricGraphemes,protectLyricWords} from './lyric-graphemes.js';
const cache=new WeakMap();
export function presentationFor(track,style){
  if(!track)return [];
  let modes=cache.get(track);if(!modes){modes=new Map();cache.set(track,modes);}if(modes.has(style))return modes.get(style);
  const source=track.lines??[],lines=[];
  if(track.liveText){
    // sendText is a complete current caption, not a sentence with karaoke timestamps. All
    // glyphs stay present until replaced; no intro/outro metadata may hide a live caption.
    const result=source.map(line=>({...line,liveText:true,words:[]}));
    modes.set(style,result);return result;
  }
  const metadata=(start,end)=>{
    const title=track.title||'音乐',text=track.artist?`${title} · ${track.artist}`:title;
    return {startTime:start,endTime:Math.max(start+.25,end),fullText:text,sentenceTimed:true,metadata:true,words:[{text,startTime:start,endTime:Math.max(start+.25,end)}]};
  };
  if(!source.length){
    const title=(track.title||'').trim()||'音乐';
    lines.push({startTime:0,endTime:Math.max(track.duration||3600,86400),fullText:title,sentenceTimed:false,metadata:true,noLyrics:true,words:[{text:title,startTime:0,endTime:.05}]});
  } else {
    if(source[0].startTime>.5)lines.push(metadata(0,source[0].startTime));
    lines.push(...source);
    const last=source.at(-1),end=Math.max(last.endTime,last.words?.at(-1)?.endTime??0);
    if((track.duration||0)>end+.5)lines.push(metadata(end,track.duration));
  }
  const result=lines.map(raw=>{
    const line={...raw,words:protectLyricWords(raw.words??[])};
    if(['claddagh','partita','tempera','hanabi','lumiere'].includes(style)&&line.sentenceTimed){const chars=lyricGraphemes(line.fullText),span=Math.max(.1,line.endTime-line.startTime);return {...line,visualSentenceMotion:true,words:chars.map((text,i)=>({text,startTime:line.startTime+span*i/chars.length,endTime:line.startTime+span*(i+1)/chars.length}))};}
    if(style==='fume'&&line.sentenceTimed)return {...line,visualFullSentence:true,words:[{text:line.fullText,startTime:line.startTime-.04,endTime:line.startTime}]};
    if(style==='diorama')return {...line,words:line.words.flatMap(word=>{const chars=lyricGraphemes(word.text);return chars.map((text,i)=>({text,startTime:word.startTime+(word.endTime-word.startTime)*i/chars.length,endTime:word.startTime+(word.endTime-word.startTime)*(i+1)/chars.length}))})};
    return line;
  });
  modes.set(style,result);return result;
}
