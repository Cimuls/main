const $=id=>document.getElementById(id);
const rates={"PS3":5000,"PS4":7000,"Steam Deck":7000};
const fixed={"Sewa PS3 bawa pulang 12 jam":45000,"Sewa PS3 bawa pulang 24 jam":75000,"Sewa PS3 + TV 32 12 jam":70000,"Sewa PS3 + TV 32 24 jam":120000,"Sewa PS4 bawa pulang 12 jam":70000,"Sewa PS4 bawa pulang 24 jam":125000,"Sewa PS4 + TV 32 12 jam":90000,"Sewa PS4 + TV 32 24 jam":160000};
const rupiah=n=>new Intl.NumberFormat('id-ID',{style:'currency',currency:'IDR',maximumFractionDigits:0}).format(n);
function price(){const s=$('service').value;return fixed[s]??(rates[s]*Number($('duration').value));}
function update(){ $('estimate').textContent='Estimasi harga: '+rupiah(price())+'. Harga final dikonfirmasi operator.';}
['service','duration'].forEach(id=>$(id).addEventListener('change',update));
$('date').min=new Date().toLocaleDateString('en-CA',{timeZone:'Asia/Jakarta'});
update();
$('bookingForm').addEventListener('submit',async e=>{
 e.preventDefault();
 const data={customer_name:$('customer').value.trim(),phone:$('phone').value.trim(),service:$('service').value,duration_hours:Number($('duration').value),booking_date:$('date').value,booking_time:$('time').value,note:$('note').value.trim(),estimated_price:price(),status:'pending'};
 if(!/^([+0-9][0-9 -]{7,18})$/.test(data.phone)){ $('bookingMessage').textContent='Periksa kembali nomor WhatsApp.';return;}
 const msg='Halo Elvano Station, saya ingin booking.\nNama: '+data.customer_name+'\nWhatsApp: '+data.phone+'\nLayanan: '+data.service+'\nDurasi: '+data.duration_hours+' jam\nTanggal: '+data.booking_date+'\nJam: '+data.booking_time+'\nEstimasi: '+rupiah(data.estimated_price)+'\nCatatan: '+(data.note||'-');
 const waUrl='https://wa.me/'+window.ELVANO_CONFIG.whatsapp+'?text='+encodeURIComponent(msg);
 const waWindow=window.open('about:blank','_blank');
 $('whatsappFallback').href=waUrl;
 $('whatsappFallback').hidden=false;
 let saved=false, failure='';
 if(!supabaseClient){failure='Database belum terhubung.';}
 else {
   const {error}=await supabaseClient.from('bookings').insert(data);
   if(error){failure=error.message;console.error('Booking save failed:',error);}
   else saved=true;
 }
 $('bookingMessage').textContent=saved?'Booking berhasil masuk ke sistem Elvano Station. Data pelanggan otomatis diperbarui. Silakan lanjutkan konfirmasi melalui WhatsApp.':'Booking belum tersimpan di database ('+failure+'). Kamu tetap bisa mengirim permintaan melalui WhatsApp, tetapi admin belum akan melihatnya di dashboard.';
 if(waWindow&&!waWindow.closed){waWindow.location.href=waUrl;}else{$('bookingMessage').textContent+=' Gunakan tombol WhatsApp di bawah untuk melanjutkan.';}
 if(saved)$('bookingForm').reset();
 update();
});
