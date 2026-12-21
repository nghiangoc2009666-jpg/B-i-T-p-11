const $ = id => document.getElementById(id);
let stomp, roomSub, roomId;

function connect(onReady) {
  stomp = new StompJs.Client({
    webSocketFactory: () => new SockJS('/ws'),
    reconnectDelay: 3000,
    heartbeatIncoming: 10000,
    heartbeatOutgoing: 10000
  });
  stomp.onConnect = () => {
    $('status').textContent = 'Đã kết nối';
    if (onReady) onReady();
  };
  stomp.onWebSocketClose = () => $('status').textContent = 'Mất kết nối, đang thử lại...';
  stomp.onStompError = () => $('status').textContent = 'Kết nối gặp sự cố';
  stomp.activate();
}

function show(m, myName) {
  const log = $('log');
  const empty = log.querySelector('.empty-conversation');
  if (empty) empty.remove();
  const div = document.createElement('div');
  div.className = 'msg' + (m.sender === myName ? ' me' : '');
  div.textContent = m.content; // textContent prevents HTML injection
  div.title = m.sender + (m.time ? ' · ' + new Date(m.time).toLocaleTimeString('vi-VN', {hour:'2-digit',minute:'2-digit'}) : '');
  log.append(div);
  log.scrollTop = log.scrollHeight;
}

async function openRoom(id, myName) {
  roomId = id;
  if (roomSub) roomSub.unsubscribe();
  $('log').replaceChildren();
  const title = $('active-room-title');
  if (title) {
    title.textContent = id;
    $('active-room-subtitle').textContent = 'Đang tiếp nhận hội thoại';
    $('text').disabled = false;
    $('form').querySelector('button').disabled = false;
    $('text').placeholder = 'Nhập phản hồi cho khách hàng...';
    const avatar = document.querySelector('.conversation-user-icon');
    if (avatar) avatar.textContent = 'KH';
  }
  if (typeof loadRooms === 'function') loadRooms();
  roomSub = stomp.subscribe('/topic/room/' + id, frame => {
    show(JSON.parse(frame.body), myName());
    if (typeof loadRooms === 'function') loadRooms();
  });
  try {
    const response = await fetch('/api/rooms/' + encodeURIComponent(id));
    if (!response.ok) throw new Error('Không thể tải lịch sử');
    const old = await response.json();
    if (id !== roomId) return;
    $('log').replaceChildren();
    if (!old.length && title) {
      const empty = document.createElement('div');
      empty.className = 'empty-conversation';
      empty.innerHTML = '<div class="empty-illustration">✉</div><strong>Chưa có tin nhắn</strong><p>Hãy gửi lời chào để bắt đầu cuộc trò chuyện.</p>';
      $('log').append(empty);
    } else old.forEach(m => show(m, myName()));
  } catch (error) {
    if (id === roomId) {
      const note = document.createElement('div');
      note.className = 'empty-conversation';
      note.textContent = 'Không thể tải lịch sử trò chuyện. Vui lòng thử lại.';
      $('log').append(note);
    }
  }
}

function bindForm(myName) {
  $('form').onsubmit = e => {
    e.preventDefault();
    const input = $('text');
    const content = input.value.trim();
    if (!content || !roomId || !stomp || !stomp.connected) return;
    stomp.publish({
      destination: '/app/chat/' + encodeURIComponent(roomId),
      body: JSON.stringify({ sender: myName(), content })
    });
    input.value = '';
    input.focus();
  };
}
