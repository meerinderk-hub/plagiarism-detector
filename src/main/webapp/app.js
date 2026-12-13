(function () {
  var MAX = 10;
  var container = document.getElementById('docs');
  var addBtn = document.getElementById('addDoc');
  var form = document.getElementById('form');

  function countWords(text) {
    var m = text.trim().match(/\S+/g);
    return m ? m.length : 0;
  }

  function renumber() {
    var panels = container.querySelectorAll('.doc');
    panels.forEach(function (panel, i) {
      var n = i + 1;
      panel.querySelector('h2').textContent = 'Document ' + n;
      panel.querySelector('.title').name = 'title' + n;
      panel.querySelector('.text').name = 'text' + n;
      panel.querySelector('.file').name = 'file' + n;
      panel.querySelector('.remove').style.display = panels.length > 2 ? '' : 'none';
    });
    addBtn.disabled = panels.length >= MAX;
  }

  function createPanel() {
    var div = document.createElement('section');
    div.className = 'doc card';
    div.innerHTML =
      '<div class="doc-head"><h2></h2>' +
      '<button type="button" class="remove link">Remove</button></div>' +
      '<input class="title" type="text" maxlength="200" placeholder="Title (optional)">' +
      '<textarea class="text" rows="8" placeholder="Paste text here, or upload TXT / PDF / DOCX below"></textarea>' +
      '<div class="doc-foot"><input class="file" type="file" accept=".txt,.pdf,.docx,text/plain,application/pdf,application/vnd.openxmlformats-officedocument.wordprocessingml.document">' +
      '<span class="count">0 words</span></div>';

    var title = div.querySelector('.title');
    var text = div.querySelector('.text');
    var count = div.querySelector('.count');

    text.addEventListener('input', function () {
      count.textContent = countWords(text.value) + ' words';
    });

    div.querySelector('.file').addEventListener('change', function (e) {
      var file = e.target.files[0];
      if (!file) return;
      if (file.size > 5 * 1024 * 1024) {
        alert('Files must be 5 MB or smaller.'); e.target.value = ''; return;
      }
      if (!/\.(txt|pdf|docx)$/i.test(file.name)) {
        alert('Only TXT, PDF or DOCX files are supported.'); e.target.value = ''; return;
      }
      if (!title.value) title.value = file.name.replace(/\.[^.]+$/, '');
      if (/\.txt$/i.test(file.name)) {
        file.text().then(function (content) {
          text.value = content;
          count.textContent = countWords(content) + ' words (TXT preview)';
        });
      } else {
        text.value = ''; // PDF/DOCX text is extracted by Java after upload.
        count.textContent = file.name + ' ready for Java extraction';
      }
    });

    div.querySelector('.remove').addEventListener('click', function () {
      div.remove();
      renumber();
    });

    container.appendChild(div);
    renumber();
  }

  addBtn.addEventListener('click', createPanel);

  form.addEventListener('submit', function (e) {
    var filled = 0;
    container.querySelectorAll('.text').forEach(function (t) {
      var f = t.closest('.doc').querySelector('.file');
      if (t.value.trim() || (f.files && f.files.length)) filled++;
    });
    if (filled < 2) {
      e.preventDefault();
      alert('Please enter or upload text for at least two documents.');
    }
  });

  createPanel();
  createPanel();
})();
