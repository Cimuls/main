const by=id=>document.getElementById(id);
const money=n=>new Intl.NumberFormat('id-ID',{style:'currency',currency:'IDR',maximumFractionDigits:0}).format(n||0);
const addCell=(row,value)=>{const td=document.createElement('td');td.textContent=value??'-';row.append(td);};
async function load(){
 if(!supabaseClient){by('adminMessage').textContent='Konfigurasi Supabase belum diisi.';return;}
 const {data:{user}}=await supabaseClient.auth.getUser();
 if(!user){by('loginPanel').hidden=false;by('dashboard').hidden=true;return;}
 const {data:profile,error:profileError}=await supabaseClient.from('profiles').select('role').eq('id',user.id).maybeSingle();
 if(profileError){by('adminMessage').textContent=profileError.message;return;}
 if(!profile||!['owner','staff'].includes(profile.role)){by('adminMessage').textContent='Akun ini tidak memiliki akses admin.';await supabaseClient.auth.signOut();return;}
 by('loginPanel').hidden=true;by('dashboard').hidden=false;
 const [bookingResult,memberResult,customerResult]=await Promise.all([
  supabaseClient.from('bookings').select('*').order('created_at',{ascending:false}).limit(100),
  supabaseClient.from('members').select('*',{count:'exact',head:true}),
  supabaseClient.from('customers').select('*',{count:'exact'}).order('updated_at',{ascending:false}).limit(200)
 ]);
 if(bookingResult.error){by('adminMessage').textContent=bookingResult.error.message;return;}
 if(customerResult.error){by('adminMessage').textContent='Data pelanggan belum siap. Jalankan supabase/booking_unification.sql terlebih dahulu. Detail: '+customerResult.error.message;return;}
 const bookings=bookingResult.data||[], customers=customerResult.data||[];
 by('totalBookings').textContent=bookings.length;
 by('pendingBookings').textContent=bookings.filter(x=>x.status==='pending').length;
 by('totalMembers').textContent=memberResult.count??0;
 by('totalCustomers').textContent=customerResult.count??customers.length;
 by('bookingRows').replaceChildren();
 for(const b of bookings){
  const tr=document.createElement('tr');
  [new Date(b.created_at).toLocaleString('id-ID'),b.customer_name,b.phone,b.service,money(b.estimated_price),b.status].forEach(v=>addCell(tr,v));
  const td=document.createElement('td'),sel=document.createElement('select');
  ['pending','confirmed','rejected','completed','cancelled'].forEach(v=>{const o=document.createElement('option');o.value=v;o.textContent=v;o.selected=v===b.status;sel.append(o);});
  sel.addEventListener('change',async()=>{
   sel.disabled=true;
   const {error}=await supabaseClient.from('bookings').update({status:sel.value}).eq('id',b.id);
   if(error){alert(error.message);sel.value=b.status;sel.disabled=false;}else await load();
  });
  td.append(sel);tr.append(td);by('bookingRows').append(tr);
 }
 by('customerRows').replaceChildren();
 for(const c of customers){
  const tr=document.createElement('tr');
  [c.name,c.phone,String(c.booking_count??0),c.updated_at?new Date(c.updated_at).toLocaleString('id-ID'):'-'].forEach(v=>addCell(tr,v));
  by('customerRows').append(tr);
 }
}
by('adminLogin').addEventListener('submit',async e=>{
 e.preventDefault();
 if(!supabaseClient){by('adminMessage').textContent='Konfigurasi Supabase belum diisi.';return;}
 const {error}=await supabaseClient.auth.signInWithPassword({email:by('adminEmail').value,password:by('adminPassword').value});
 by('adminMessage').textContent=error?.message||'';
 if(!error)await load();
});
by('reloadBtn').addEventListener('click',load);
by('logoutAdmin').addEventListener('click',async()=>{if(supabaseClient)await supabaseClient.auth.signOut();location.reload();});
if(supabaseClient)load();else by('adminMessage').textContent='Isi config.js dan jalankan supabase/schema.sql serta supabase/booking_unification.sql.';
