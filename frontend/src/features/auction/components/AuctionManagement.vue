<template>
  <section class="management">
    <h2>{{ tr('Auction schedule','拍卖日程') }}</h2>
    <el-button @click="load" :loading="busy">{{ tr('Refresh','刷新') }}</el-button>
    <el-alert v-if="error" :title="error" type="error" :closable="false" />
    <div v-for="a in upcoming" :key="a.id" class="entry">
      <span>#{{ a.id }} · {{ tr('Product','商品') }} #{{ a.productId }} · {{ date(a.startsAt) }} · {{ status(a.status) }} · ¥{{ a.startingPrice }}</span>
      <el-button @click="$emit('select',a.id)">{{ tr('View auction','查看拍卖') }}</el-button>
      <el-button v-if="role==='ADMIN'" type="danger" @click="cancel(a.id)">{{ tr('Cancel','取消') }}</el-button>
    </div>
    <p v-if="!upcoming.length">{{ tr('No upcoming auctions','暂无即将开始的拍卖') }}</p>
    <template v-if="role==='SELLER'">
      <h2>{{ tr('Request an auction','申请拍卖') }}</h2>
      <el-form label-position="top" @submit.prevent="submit">
        <el-form-item :label="tr('Product ID','商品编号')"><el-input v-model="productId" /></el-form-item>
        <el-form-item :label="tr('Starting price (CNY)','起拍价（元）')"><el-input-number v-model="price" :min="0.01" :precision="2" /></el-form-item>
        <el-form-item :label="tr('Note','备注')"><el-input v-model="note" type="textarea" maxlength="1000" /></el-form-item>
        <el-button native-type="submit" type="primary" :loading="busy">{{ tr('Submit request','提交申请') }}</el-button>
      </el-form>
    </template>
    <template v-if="role==='SELLER'||role==='ADMIN'">
      <h2>{{ tr('Auction requests','拍卖申请') }}</h2>
      <div v-for="r in requests" :key="r.id" class="entry">
        <div>#{{r.id}} · {{tr('Product','商品')}} #{{r.product_id}} · ¥{{r.proposed_starting_price}} · {{status(r.status)}}<p>{{r.seller_note}}</p><p>{{r.review_note}}</p></div>
        <el-button v-if="r.auction_id" @click="$emit('select',r.auction_id)">{{tr('View auction','查看拍卖')}}</el-button>
        <template v-if="r.status==='PENDING'">
          <el-button v-if="role==='SELLER'" @click="act(()=>auctionApi.withdraw(r.id))">{{tr('Withdraw','撤回')}}</el-button>
          <template v-else>
            <el-button type="primary" @click="openApproval(r.id)">{{tr('Approve','批准')}}</el-button>
            <el-button type="danger" @click="reject(r.id)">{{tr('Reject','拒绝')}}</el-button>
          </template>
        </template>
      </div>
    </template>
    <el-dialog v-model="dialog" :title="tr('Schedule auction','安排拍卖')" width="min(480px, 95vw)">
      <el-form label-position="top">
        <el-form-item :label="tr('Start time (your local time)','开始时间（本地时间）')"><el-date-picker v-model="start" type="datetime" /></el-form-item>
        <el-form-item :label="tr('Capacity','人数上限')"><el-input-number v-model="capacity" :min="5" :max="10" /></el-form-item>
      </el-form>
      <el-button type="primary" :loading="busy" @click="approve">{{tr('Confirm schedule','确认日程')}}</el-button>
    </el-dialog>
  </section>
</template>
<script setup>
import { ref, watch, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessageBox } from 'element-plus'
import { auctionApi } from '../api/auctionApi'
const props=defineProps({role:String})
defineEmits(['select'])
const {locale}=useI18n()
const tr=(en,zh)=>locale.value==='zh-CN'?zh:en
const status=s=>({PENDING:tr('Pending','待审核'),APPROVED:tr('Approved','已批准'),REJECTED:tr('Rejected','已拒绝'),WITHDRAWN:tr('Withdrawn','已撤回'),SCHEDULED:tr('Scheduled','已安排'),JOINING:tr('Joining','报名中'),BIDDING:tr('Bidding','竞价中'),CANCELLED:tr('Cancelled','已取消'),SETTLING:tr('Awaiting checkout','待结算'),COMPLETED:tr('Completed','已完成')}[s]||s)
const date=d=>new Date(d).toLocaleString(locale.value)
const upcoming=ref([]),requests=ref([]),busy=ref(false),error=ref('')
const productId=ref(''),price=ref(1),note=ref(''),dialog=ref(false),start=ref(null),capacity=ref(5),selected=ref(null)
async function load(){busy.value=true;error.value='';try{upcoming.value=await auctionApi.upcoming();requests.value=props.role==='SELLER'?await auctionApi.mine():props.role==='ADMIN'?await auctionApi.adminRequests():[]}catch(e){error.value=e.message}finally{busy.value=false}}
async function act(fn){if(busy.value)return false;busy.value=true;error.value='';try{await fn();await load();return true}catch(e){error.value=e.message;return false}finally{busy.value=false}}
async function submit(){const id=Number(productId.value);if(!Number.isSafeInteger(id)||id<=0){error.value=tr('Enter a valid product ID','请输入有效商品编号');return}if(await act(()=>auctionApi.submit({productId:id,startingPrice:price.value,note:note.value}))){productId.value='';note.value=''}}
function openApproval(id){selected.value=id;start.value=null;dialog.value=true}
async function approve(){if(!start.value||new Date(start.value)<=new Date()){error.value=tr('Choose a future time','请选择未来时间');return}if(await act(()=>auctionApi.approve(selected.value,{startsAt:new Date(start.value).toISOString(),capacity:capacity.value})))dialog.value=false}
async function reason(){try{return (await ElMessageBox.prompt(tr('Enter reason','请输入原因'),tr('Confirm','确认'),{inputValidator:v=>!!v?.trim()&&v.length<=1000})).value}catch{return null}}
async function reject(id){const n=await reason();if(n)await act(()=>auctionApi.reject(id,n))}
async function cancel(id){const n=await reason();if(n)await act(()=>auctionApi.cancel(id,n))}
onMounted(load)
watch(()=>props.role,load)
</script>
<style scoped>
.management{padding:20px;margin:16px 0;border:1px solid var(--el-border-color);border-radius:12px;background:var(--el-bg-color);color:var(--el-text-color-primary)}
.entry{display:flex;align-items:center;gap:12px;flex-wrap:wrap;padding:12px 0;border-bottom:1px solid var(--el-border-color)}
.entry>span,.entry>div{flex:1}.management h2{margin:16px 0}.management .el-form{max-width:520px}
</style>
