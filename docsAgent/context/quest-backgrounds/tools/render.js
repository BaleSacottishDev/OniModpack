const {chromium}=require('playwright');const fs=require('fs');const path=require('path');
(async()=>{
 const dir=path.join(__dirname,'..','shaders'), out=process.argv[3]||'/tmp/quest-bg-preview'; fs.mkdirSync(out,{recursive:true});
 const b=await chromium.launch({args:['--use-gl=angle','--use-angle=swiftshader','--enable-unsafe-swiftshader','--ignore-gpu-blocklist']});
 const pg=await b.newPage({viewport:{width:1280,height:720},deviceScaleFactor:1});
 await pg.setContent('<body style="margin:0;background:#000"><canvas id=c width=1280 height=720></canvas></body>');
 for(const f of fs.readdirSync(dir).filter(x=>x.endsWith('.fsh')).sort()){
  const src=fs.readFileSync(path.join(dir,f),'utf8').replace('#version 330','#version 300 es\nprecision highp float;');
  for(const t of (process.argv[2]||'7').split(',').map(Number)){
  const r=await pg.evaluate(({src,t})=>{
   const c=document.getElementById('c');const gl=c.getContext('webgl2',{preserveDrawingBuffer:true});if(!gl)return 'no webgl2';
   const vs=gl.createShader(gl.VERTEX_SHADER);gl.shaderSource(vs,'#version 300 es\nin vec2 a;out vec2 texCoord0;void main(){texCoord0=vec2(a.x*0.5+0.5,0.5-a.y*0.5);gl_Position=vec4(a,0.,1.);}');gl.compileShader(vs);
   const fsh=gl.createShader(gl.FRAGMENT_SHADER);gl.shaderSource(fsh,src);gl.compileShader(fsh);
   if(!gl.getShaderParameter(fsh,gl.COMPILE_STATUS))return 'ERR '+gl.getShaderInfoLog(fsh);
   const p=gl.createProgram();gl.attachShader(p,vs);gl.attachShader(p,fsh);gl.linkProgram(p);if(!gl.getProgramParameter(p,gl.LINK_STATUS))return 'LINK '+gl.getProgramInfoLog(p);
   gl.useProgram(p);const buf=gl.createBuffer();gl.bindBuffer(gl.ARRAY_BUFFER,buf);gl.bufferData(gl.ARRAY_BUFFER,new Float32Array([-1,-1,1,-1,-1,1,1,1]),gl.STATIC_DRAW);
   const l=gl.getAttribLocation(p,'a');gl.enableVertexAttribArray(l);gl.vertexAttribPointer(l,2,gl.FLOAT,false,0,0);
   const u=n=>gl.getUniformLocation(p,n);gl.uniform2f(u('size'),1280,720);gl.uniform2f(u('scrollOffset'),t*40,t*15);gl.uniform2f(u('scrollSize'),3000,2000);gl.uniform1f(u('time'),t);gl.uniform1f(u('zoom'),16);
   const t0=performance.now();gl.viewport(0,0,1280,720);gl.drawArrays(gl.TRIANGLE_STRIP,0,4);gl.finish();return 'ok '+(performance.now()-t0).toFixed(0)+'ms';
  },{src,t});
  console.log(f,t,r);
  if(r.startsWith('ok')) await pg.locator('#c').screenshot({path:path.join(out,f.replace('.fsh','')+(t==7?'':'_t'+t)+'.png')});
  }
 }
 await b.close();
})();
