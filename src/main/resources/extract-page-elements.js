(function () {
  function trunc(s, n) {
    if (s == null || s === '') return '';
    s = String(s).replace(/\s+/g, ' ').trim();
    return s.length <= n ? s : s.slice(0, n) + '\u2026';
  }

  function attr(el, name) {
    var v = el.getAttribute(name);
    return v == null ? '' : v;
  }

  function labelFor(el) {
    try {
      if (el.labels && el.labels.length > 0) {
        return trunc(
          Array.from(el.labels)
            .map(function (l) {
              return l.textContent || '';
            })
            .join(' | '),
          160
        );
      }
    } catch (e) {}
    var id = el.id;
    if (id) {
      try {
        var lab = document.querySelector(
          'label[for="' + id.replace(/\\/g, '\\\\').replace(/"/g, '\\"') + '"]'
        );
        if (lab) return trunc(lab.textContent || '', 160);
      } catch (e2) {}
    }
    var ale = attr(el, 'aria-labelledby');
    if (ale) {
      var ids = ale.split(/\s+/).filter(Boolean);
      var parts = [];
      for (var i = 0; i < ids.length; i++) {
        var node = document.getElementById(ids[i]);
        if (node) parts.push(node.textContent || '');
      }
      if (parts.length) return trunc(parts.join(' '), 160);
    }
    var al = attr(el, 'aria-label');
    if (al) return trunc(al, 160);
    return '';
  }

  function fieldsetLegend(el) {
    if (!el.closest) return '';
    var fs = el.closest('fieldset');
    if (!fs) return '';
    var leg = fs.querySelector('legend');
    return leg ? trunc(leg.textContent || '', 120) : '';
  }

  function textSnippet(el, maxLen) {
    maxLen = maxLen || 80;
    var t = attr(el, 'aria-label') || attr(el, 'title') || attr(el, 'placeholder');
    if (t) return trunc(t, maxLen);
    if (el.innerText) return trunc(el.innerText, maxLen);
    return '';
  }

  function componentType(el, tag) {
    tag = tag.toUpperCase();
    if (tag === 'A' && attr(el, 'href')) return 'link';
    if (tag === 'BUTTON') return 'action_button';
    if (tag === 'SELECT') return 'select_control';
    if (tag === 'TEXTAREA') return 'text_area';
    if (attr(el, 'contenteditable') === 'true') return 'content_editable';
    if (tag === 'INPUT') {
      var it = (attr(el, 'type') || 'text').toLowerCase();
      if (it === 'submit' || it === 'button' || it === 'reset' || it === 'image')
        return 'action_button';
      return 'input_field';
    }
    var role = (attr(el, 'role') || '').toLowerCase();
    if (role === 'button') return 'action_button';
    if (role === 'textbox' || role === 'searchbox') return 'input_field';
    if (role === 'combobox') return 'select_control';
    return 'interactive';
  }

  var selector = [
    'input',
    'select',
    'textarea',
    'button',
    'a[href]',
    '[role="button"]',
    '[role="textbox"]',
    '[role="combobox"]',
    '[role="searchbox"]',
    '[contenteditable="true"]',
  ].join(', ');

  var seen = new Set();
  var nodes = document.querySelectorAll(selector);
  var results = [];

  nodes.forEach(function (el) {
    if (seen.has(el)) return;
    seen.add(el);
    var tag = el.tagName;
    var ct = componentType(el, tag);
    var attrs = {
      id: trunc(attr(el, 'id'), 80),
      name: attr(el, 'name'),
      className: trunc(attr(el, 'class') || '', 120),
      type: attr(el, 'type'),
      placeholder: attr(el, 'placeholder'),
      role: attr(el, 'role'),
      href: trunc(attr(el, 'href'), 200),
      ariaLabel: attr(el, 'aria-label'),
      title: trunc(attr(el, 'title'), 120),
    };
    results.push({
      tag: tag,
      componentType: ct,
      label: labelFor(el),
      textSnippet: textSnippet(el, 80),
      fieldsetLegend: fieldsetLegend(el),
      attributes: attrs,
    });
  });

  return JSON.stringify(results);
})();
