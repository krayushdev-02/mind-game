// Mind Games - Interactive Web Game Logic & Audio Synthesis Engine

let currentGrade = 1;
let currentQuestionIndex = 0;
let currentScore = 0;
let questionsList = [];
let audioCtx = null;

// Sound Effects via Web Audio API
function initAudio() {
  if (!audioCtx) {
    audioCtx = new (window.AudioContext || window.webkitAudioContext)();
  }
}

function playSound(type) {
  try {
    initAudio();
    if (!audioCtx) return;
    const osc = audioCtx.createOscillator();
    const gain = audioCtx.createGain();
    osc.connect(gain);
    gain.connect(audioCtx.destination);

    const now = audioCtx.currentTime;
    if (type === 'correct') {
      osc.frequency.setValueAtTime(523.25, now); // C5
      osc.frequency.exponentialRampToValueAtTime(659.25, now + 0.1); // E5
      osc.frequency.exponentialRampToValueAtTime(783.99, now + 0.2); // G5
      gain.gain.setValueAtTime(0.3, now);
      gain.gain.exponentialRampToValueAtTime(0.01, now + 0.3);
      osc.start(now);
      osc.stop(now + 0.3);
    } else if (type === 'wrong') {
      osc.type = 'sawtooth';
      osc.frequency.setValueAtTime(220, now); // A3
      osc.frequency.linearRampToValueAtTime(150, now + 0.2);
      gain.gain.setValueAtTime(0.3, now);
      gain.gain.exponentialRampToValueAtTime(0.01, now + 0.25);
      osc.start(now);
      osc.stop(now + 0.25);
    }
  } catch (e) {
    // Ignore audio errors if blocked by browser
  }
}

// Particle Canvas Animation in Background
function initParticles() {
  const canvas = document.getElementById('particleCanvas');
  if (!canvas) return;
  const ctx = canvas.getContext('2d');

  function resize() {
    canvas.width = window.innerWidth;
    canvas.height = window.innerHeight;
  }
  window.addEventListener('resize', resize);
  resize();

  const particles = [];
  const count = 40;
  for (let i = 0; i < count; i++) {
    particles.push({
      x: Math.random() * canvas.width,
      y: Math.random() * canvas.height,
      r: Math.random() * 2 + 1,
      dx: (Math.random() - 0.5) * 0.4,
      dy: (Math.random() - 0.5) * 0.4,
      opacity: Math.random() * 0.5 + 0.1
    });
  }

  function render() {
    ctx.clearRect(0, 0, canvas.width, canvas.height);
    ctx.fillStyle = 'rgba(99, 102, 241, 0.4)';

    particles.forEach(p => {
      p.x += p.dx;
      p.y += p.dy;
      if (p.x < 0) p.x = canvas.width;
      if (p.x > canvas.width) p.x = 0;
      if (p.y < 0) p.y = canvas.height;
      if (p.y > canvas.height) p.y = 0;

      ctx.beginPath();
      ctx.arc(p.x, p.y, p.r, 0, Math.PI * 2);
      ctx.fill();
    });

    requestAnimationFrame(render);
  }
  render();
}

// Logic Question Generators (matching Mind Games Android LogicQuestGenerator)
function generateQuestions(grade, count = 10) {
  const list = [];
  for (let i = 1; i <= count; i++) {
    if (grade <= 2) {
      list.push(generateLowGradeQuestion(i));
    } else if (grade === 3) {
      list.push(generateMidGradeQuestion(i));
    } else {
      list.push(generateHighGradeQuestion(i));
    }
  }
  return shuffleArray(list);
}

function generateLowGradeQuestion(id) {
  const type = Math.floor(Math.random() * 3);
  if (type === 0) {
    // Pattern Completion
    const shapes = ["🔺", "🔵", "🟩", "⭐️", "💛", "💜", "🌸", "🍀"];
    const s1 = shapes[Math.floor(Math.random() * shapes.length)];
    let s2 = shapes[Math.floor(Math.random() * shapes.length)];
    while (s2 === s1) s2 = shapes[Math.floor(Math.random() * shapes.length)];

    return {
      id,
      category: "Pattern",
      text: "What comes next in the pattern?",
      emoji: `${s1}  ${s2}  ${s1}  ${s2}  [ ? ]`,
      options: shuffleArray([s1, s2, "🎁", "🎈"]),
      correctAnswer: s1
    };
  } else if (type === 1) {
    // Counting Puzzles
    const count = Math.floor(Math.random() * 5) + 3;
    const items = ["🍎", "🎈", "🐶", "🦁", "🚗", "🧸"];
    const item = items[Math.floor(Math.random() * items.length)];
    const rep = Array(count).fill(item).join(" ");

    const wrong1 = count + 1;
    const wrong2 = count - 1;
    const wrong3 = count + 2;

    return {
      id,
      category: "Counting",
      text: `Count the items! How many ${item} do you see?`,
      emoji: rep,
      options: shuffleArray([count.toString(), wrong1.toString(), wrong2.toString(), wrong3.toString()]),
      correctAnswer: count.toString()
    };
  } else {
    // Odd-One-Out
    const sets = [
      { options: ["🍎", "🍌", "🍓", "🥦"], correct: "🥦" },
      { options: ["🐶", "🐱", "🐰", "🚗"], correct: "🚗" },
      { options: ["✈️", "🚀", "🚁", "🐠"], correct: "🐠" },
      { options: ["⚽️", "🏀", "🎾", "🍦"], correct: "🍦" }
    ];
    const item = sets[Math.floor(Math.random() * sets.length)];
    return {
      id,
      category: "Comparison",
      text: "Which item does NOT belong with the others?",
      emoji: item.options.join(" "),
      options: shuffleArray([...item.options]),
      correctAnswer: item.correct
    };
  }
}

function generateMidGradeQuestion(id) {
  const type = Math.floor(Math.random() * 2);
  if (type === 0) {
    // Number Sequence
    const start = Math.floor(Math.random() * 10) + 1;
    const step = Math.floor(Math.random() * 4) + 2;
    const seq = [start, start + step, start + step * 2, start + step * 3];
    const correct = (start + step * 4).toString();

    return {
      id,
      category: "Sequences",
      text: "Find the missing number in the sequence!",
      emoji: `${seq.join("  ➜  ")}  ➜  [ ? ]`,
      options: shuffleArray([correct, (parseInt(correct) + 2).toString(), (parseInt(correct) - 3).toString(), (parseInt(correct) + 5).toString()]),
      correctAnswer: correct
    };
  } else {
    // Spatial / Visual Logic
    const puzzles = [
      { text: "If RED is opposite BLUE, and GREEN is opposite YELLOW, what is opposite RED?", correct: "BLUE", options: ["BLUE", "GREEN", "YELLOW", "PURPLE"] },
      { text: "A square has 4 corners. If you cut 1 corner straight off, how many corners are left?", correct: "5", options: ["3", "4", "5", "6"] },
      { text: "Which clock hand moves faster?", correct: "Minute Hand", options: ["Hour Hand", "Minute Hand", "Second Hand", "Both are equal"] }
    ];
    const p = puzzles[Math.floor(Math.random() * puzzles.length)];
    return {
      id,
      category: "Visual Logic",
      text: p.text,
      emoji: "🧩 💡",
      options: shuffleArray([...p.options]),
      correctAnswer: p.correct
    };
  }
}

function generateHighGradeQuestion(id) {
  const type = Math.floor(Math.random() * 2);
  if (type === 0) {
    // Logic Deduction
    const riddles = [
      { text: "I have keys but no locks. I have space but no room. You can enter, but can't go outside. What am I?", correct: "Keyboard", options: ["Keyboard", "Map", "Chest", "Clock"] },
      { text: "What gets wetter the more it dries?", correct: "Towel", options: ["Towel", "Sponge", "Water", "Cloud"] },
      { text: "If 3 cats catch 3 mice in 3 minutes, how many cats are needed to catch 100 mice in 100 minutes?", correct: "3 cats", options: ["3 cats", "100 cats", "30 cats", "1 cat"] }
    ];
    const r = riddles[Math.floor(Math.random() * riddles.length)];
    return {
      id,
      category: "Deduction",
      text: r.text,
      emoji: "🧠 🔍",
      options: shuffleArray([...r.options]),
      correctAnswer: r.correct
    };
  } else {
    // Math Puzzle
    const a = Math.floor(Math.random() * 12) + 3;
    const b = Math.floor(Math.random() * 8) + 2;
    const ans = a * b;
    return {
      id,
      category: "Math Logic",
      text: `Solve the riddle: What is ${a} × ${b}?`,
      emoji: "🔢 ⚡",
      options: shuffleArray([ans.toString(), (ans + 4).toString(), (ans - b).toString(), (ans + 10).toString()]),
      correctAnswer: ans.toString()
    };
  }
}

function shuffleArray(arr) {
  return arr.sort(() => Math.random() - 0.5);
}

// UI Navigation Functions
function selectGrade(grade) {
  initAudio();
  currentGrade = grade;
  currentScore = 0;
  currentQuestionIndex = 0;
  questionsList = generateQuestions(grade, 10);

  document.getElementById('gradeSelectionView').classList.remove('active');
  document.getElementById('resultsView').classList.remove('active');
  document.getElementById('quizView').classList.add('active');

  renderQuestion();
}

function resetToGradeSelection() {
  document.getElementById('quizView').classList.remove('active');
  document.getElementById('resultsView').classList.remove('active');
  document.getElementById('gradeSelectionView').classList.add('active');
}

function renderQuestion() {
  const q = questionsList[currentQuestionIndex];
  if (!q) {
    showResults();
    return;
  }

  document.getElementById('categoryBadge').innerText = q.category;
  document.getElementById('questionCounter').innerText = `Question ${currentQuestionIndex + 1}/10`;
  document.getElementById('questionEmojiArea').innerText = q.emoji || '';
  document.getElementById('questionText').innerText = q.text;
  document.getElementById('scoreText').innerText = currentScore;

  // Update progress bar
  const progressPercent = ((currentQuestionIndex + 1) / 10) * 100;
  document.getElementById('quizProgressBar').style.width = `${progressPercent}%`;

  // Hide feedback box
  const fb = document.getElementById('feedbackBox');
  fb.className = 'feedback-box';
  fb.style.display = 'none';

  // Render options
  const grid = document.getElementById('optionsGrid');
  grid.innerHTML = '';
  q.options.forEach(opt => {
    const btn = document.createElement('button');
    btn.className = 'option-btn';
    btn.innerText = opt;
    btn.onclick = () => handleAnswer(opt, btn, q.correctAnswer);
    grid.appendChild(btn);
  });
}

function handleAnswer(selected, selectedBtn, correct) {
  const buttons = document.querySelectorAll('.option-btn');
  buttons.forEach(b => b.disabled = true);

  const fb = document.getElementById('feedbackBox');
  fb.style.display = 'block';

  if (selected === correct) {
    selectedBtn.classList.add('correct');
    fb.className = 'feedback-box correct';
    fb.innerHTML = `✨ Correct! Great logic!`;
    currentScore++;
    document.getElementById('scoreText').innerText = currentScore;
    playSound('correct');
  } else {
    selectedBtn.classList.add('wrong');
    fb.className = 'feedback-box wrong';
    fb.innerHTML = `❌ Oops! Correct answer was: <strong>${correct}</strong>`;
    playSound('wrong');

    // Highlight correct button
    buttons.forEach(b => {
      if (b.innerText === correct) b.classList.add('correct');
    });
  }

  setTimeout(() => {
    currentQuestionIndex++;
    if (currentQuestionIndex < questionsList.length) {
      renderQuestion();
    } else {
      showResults();
    }
  }, 1600);
}

function showResults() {
  document.getElementById('quizView').classList.remove('active');
  document.getElementById('resultsView').classList.add('active');
  document.getElementById('finalScore').innerText = `${currentScore} / 10`;
}

// Initialize on DOM Ready
document.addEventListener('DOMContentLoaded', () => {
  initParticles();
});
